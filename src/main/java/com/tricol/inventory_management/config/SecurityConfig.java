package com.tricol.inventory_management.config;

import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTParser;
import com.tricol.inventory_management.filters.JwtAuthenticationFilter;
import com.tricol.inventory_management.model.User;
import com.tricol.inventory_management.model.UserPermissions;
import com.tricol.inventory_management.repository.UserRepository;
import com.tricol.inventory_management.utils.JwtUtil;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationManagerResolver;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.resource.OAuth2ResourceServerConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;


//    @Bean
//    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
//        return new JwtAuthenticationFilter(jwtUtil, userDetailsService);
//    }

    @Bean
    @Transactional
    public UserDetailsService userDetailsService() {
        return username -> {
            User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Username not found"));

            Set<String> permissions = new HashSet<>();
            Set<GrantedAuthority> grantedAuthorities = new HashSet<>();
            if (user.getRole() != null && !user.getRole().getPermissions().isEmpty()) {
                permissions = user.getRole().getPermissions().stream()
                        .map(p -> p.getName())
                        .collect(Collectors.toSet());
                for (UserPermissions up : user.getPermissions()) {
                    if (up.isEnabled()) {
                        permissions.add(up.getPermission().getName());
                    } else {
                        permissions.remove(up.getPermission().getName());
                    }
                }
                grantedAuthorities = permissions.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toSet());
            }
            return new org.springframework.security.core.userdetails.User(
                    user.getUsername(),
                    user.getPassword(),
                    grantedAuthorities
            );
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    AuthenticationManager localAuthenticationManager(JwtDecoder localJwtDecoder) {
        log.info("Creating Keycloak AuthenticationManager with decoder: {}", localJwtDecoder.getClass());
        JwtAuthenticationProvider provider = new JwtAuthenticationProvider(localJwtDecoder);
        return new ProviderManager(provider);
    }

    @Bean
    AuthenticationManager keycloakAuthenticationManager(JwtDecoder keycloakJwtDecoder) {
        log.info("Creating Keycloak AuthenticationManager with decoder: {}", keycloakJwtDecoder.getClass());
        JwtAuthenticationProvider provider = new JwtAuthenticationProvider(keycloakJwtDecoder);
        return new ProviderManager(provider);
    }


    @Bean
    AuthenticationManagerResolver<HttpServletRequest> authenticationManagerResolver(
            AuthenticationManager localAuthenticationManager,
            AuthenticationManager keycloakAuthenticationManager
    ) {
        return request -> {
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return null;
            }

            String token = authHeader.substring(7);

            try {
                com.nimbusds.jwt.JWT jwt = com.nimbusds.jwt.JWTParser.parse(token);
                String issuer = jwt.getJWTClaimsSet().getIssuer();
                log.info("Token issuer: {}", issuer);

                if ("http://localhost:9090/realms/myrealm".equals(issuer)) {
                    return keycloakAuthenticationManager;
                }

            } catch (Exception e) {
                throw new RuntimeException("Failed to parse JWT", e);
            }

            return localAuthenticationManager;
        };
    }


    @Bean
    public SecurityFilterChain securityFilterChain(
            org.springframework.security.config.annotation.web.builders.HttpSecurity http, AuthenticationManagerResolver<HttpServletRequest> resolver
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .anyRequest().authenticated()
                ).oauth2ResourceServer(rs -> {
                    rs.authenticationManagerResolver(resolver);
                });

        return http.build();
    }

    @Bean
    JwtDecoder localJwtDecoder(@Value("${app.jwt.secret}") String secret) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return NimbusJwtDecoder.withSecretKey(key).build();
    }

    @Bean
    JwtDecoder keycloakJwtDecoder(
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuer
    ) {
        return JwtDecoders.fromIssuerLocation(issuer);
    }
}

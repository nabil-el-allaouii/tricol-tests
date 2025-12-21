package com.tricol.inventory_management.service;

import com.tricol.inventory_management.model.User;
import com.tricol.inventory_management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void login(String username, String password){
        authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(username, password));
    }

    public void register(String username , String password){
        if(userRepository.findByUsername(username).isPresent()){
            throw new RuntimeException("user already exists");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
    }
}

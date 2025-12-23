package com.tricol.inventory_management.controller;


import com.tricol.inventory_management.dto.request.create.LoginRequest;
import com.tricol.inventory_management.dto.request.create.RegisterRequest;
import com.tricol.inventory_management.dto.response.LoginResponse;
import com.tricol.inventory_management.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest user) {
        log.info(user.getUsername());
        LoginResponse token = authService.login(user.getUsername(), user.getPassword());
        return  ResponseEntity.ok(token);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest user) {
        authService.register(user.getUsername() , user.getPassword());
        return ResponseEntity.ok().build();
    }
}

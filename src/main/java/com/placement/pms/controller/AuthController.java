package com.placement.pms.controller;

import com.placement.pms.dto.ApiResponse;
import com.placement.pms.dto.auth.*;
import com.placement.pms.entity.UserAccount;
import com.placement.pms.entity.UserRole;
import com.placement.pms.exception.DuplicateResourceException;
import com.placement.pms.repository.UserAccountRepository;
import com.placement.pms.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        if (request.getRole() == UserRole.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    ApiResponse.<AuthResponse>builder().success(false)
                            .message("Public admin registration is disabled").build());
        }
        if (repository.existsByUsernameIgnoreCase(request.getUsername())) {
            throw new DuplicateResourceException("Username already exists");
        }
        UserAccount account = repository.save(UserAccount.builder().username(request.getUsername().trim())
                .password(passwordEncoder.encode(request.getPassword())).role(request.getRole()).build());
        UserDetails details = userDetailsService.loadUserByUsername(account.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Registered successfully",
                new AuthResponse(jwtService.generateToken(details), account.getUsername(), account.getRole())));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.getUsername(), request.getPassword()));
        UserAccount account = repository.findByUsernameIgnoreCase(request.getUsername()).orElseThrow();
        UserDetails details = userDetailsService.loadUserByUsername(account.getUsername());
        return ApiResponse.success("Login successful",
                new AuthResponse(jwtService.generateToken(details), account.getUsername(), account.getRole()));
    }
}

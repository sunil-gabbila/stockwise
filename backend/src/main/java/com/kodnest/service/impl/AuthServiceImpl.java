package com.kodnest.service.impl;

import com.kodnest.dto.AuthRequest;
import com.kodnest.dto.AuthResponse;
import com.kodnest.model.User;
import com.kodnest.repository.UserRepository;
import com.kodnest.service.AuthService;
import com.kodnest.config.JwtService;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public AuthServiceImpl(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) { this.users = users; this.passwordEncoder = passwordEncoder; this.jwtService = jwtService; }
    public AuthResponse register(AuthRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        users.save(new User(email, passwordEncoder.encode(request.password())));
        return new AuthResponse(jwtService.create(email), email);
    }
    public AuthResponse login(AuthRequest request) {
        String email = normalize(request.email());
        User user = users.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect."));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.");
        return new AuthResponse(jwtService.create(email), email);
    }
    private String normalize(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}

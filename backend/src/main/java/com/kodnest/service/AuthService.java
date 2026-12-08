package com.kodnest.service;

import com.kodnest.dto.AuthRequest;
import com.kodnest.dto.AuthResponse;

public interface AuthService {
    AuthResponse register(AuthRequest request);
    AuthResponse login(AuthRequest request);
}

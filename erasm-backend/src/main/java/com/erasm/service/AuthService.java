package com.erasm.service;

import com.erasm.dto.request.LoginRequest;
import com.erasm.dto.request.RegisterRequest;
import com.erasm.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}

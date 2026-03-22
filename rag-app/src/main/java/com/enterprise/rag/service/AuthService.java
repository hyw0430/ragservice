package com.enterprise.rag.service;

import com.enterprise.rag.controller.dto.LoginRequest;
import com.enterprise.rag.controller.dto.RegisterRequest;
import com.enterprise.rag.controller.dto.TokenResponse;

public interface AuthService {

    TokenResponse login(LoginRequest request);

    void register(RegisterRequest request);
}

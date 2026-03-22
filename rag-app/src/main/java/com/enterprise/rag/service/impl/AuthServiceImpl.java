package com.enterprise.rag.service.impl;

import com.enterprise.rag.controller.dto.LoginRequest;
import com.enterprise.rag.controller.dto.RegisterRequest;
import com.enterprise.rag.controller.dto.TokenResponse;
import com.enterprise.rag.domain.entity.AppUserEntity;
import com.enterprise.rag.properties.RagSecurityProperties;
import com.enterprise.rag.repository.AppUserRepository;
import com.enterprise.rag.security.JwtService;
import com.enterprise.rag.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RagSecurityProperties securityProperties;

    public AuthServiceImpl(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RagSecurityProperties securityProperties) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.securityProperties = securityProperties;
    }

    @Override
    public TokenResponse login(LoginRequest request) {
        AppUserEntity user = appUserRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));
        if (!user.isEnabled()) {
            throw new IllegalArgumentException("账号已禁用");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return buildTokenResponse(user.getUsername());
    }

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        if (!securityProperties.isAllowRegistration()) {
            throw new IllegalStateException("当前不允许自助注册");
        }
        String username = request.username().trim();
        if (appUserRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在");
        }
        AppUserEntity entity = new AppUserEntity();
        entity.setUsername(username);
        entity.setPasswordHash(passwordEncoder.encode(request.password()));
        entity.setEnabled(true);
        entity.setCreatedAt(Instant.now());
        appUserRepository.save(entity);
    }

    private TokenResponse buildTokenResponse(String username) {
        String token = jwtService.createToken(username);
        long seconds = securityProperties.getJwtExpirationMinutes() * 60L;
        return new TokenResponse(token, "Bearer", seconds);
    }
}

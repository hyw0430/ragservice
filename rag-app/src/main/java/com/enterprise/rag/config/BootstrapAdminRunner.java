package com.enterprise.rag.config;

import com.enterprise.rag.domain.entity.AppUserEntity;
import com.enterprise.rag.properties.RagSecurityProperties;
import com.enterprise.rag.repository.AppUserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * 首次启动时可选创建内置管理员（仅当库中无任何用户）。
 */
@Component
public class BootstrapAdminRunner implements ApplicationRunner {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final RagSecurityProperties securityProperties;

    public BootstrapAdminRunner(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            RagSecurityProperties securityProperties) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityProperties = securityProperties;
    }

    @Override
    public void run(ApplicationArguments args) {
        RagSecurityProperties.Bootstrap b = securityProperties.getBootstrap();
        if (!b.isEnabled() || appUserRepository.count() > 0) {
            return;
        }
        String username = b.getUsername().trim();
        if (username.isEmpty()) {
            return;
        }
        if (appUserRepository.existsByUsername(username)) {
            return;
        }
        AppUserEntity entity = new AppUserEntity();
        entity.setUsername(username);
        entity.setPasswordHash(passwordEncoder.encode(b.getPassword()));
        entity.setEnabled(true);
        entity.setCreatedAt(Instant.now());
        appUserRepository.save(entity);
    }
}

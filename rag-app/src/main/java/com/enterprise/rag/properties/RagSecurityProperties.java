package com.enterprise.rag.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT、注册策略、HTTP 层限流（与 Ollama 侧限流独立）。
 */
@ConfigurationProperties(prefix = "rag.security")
public class RagSecurityProperties {

    /**
     * HS256 密钥，生产环境必须通过环境变量覆盖，长度建议 ≥ 32 字节。
     */
    private String jwtSecret = "dev-only-change-me-in-production-min-32-chars!!";

    private int jwtExpirationMinutes = 120;

    private boolean allowRegistration = true;

    private final Bootstrap bootstrap = new Bootstrap();

    private final HttpRateLimit httpRateLimit = new HttpRateLimit();

    public String getJwtSecret() {
        return jwtSecret;
    }

    public void setJwtSecret(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public int getJwtExpirationMinutes() {
        return jwtExpirationMinutes;
    }

    public void setJwtExpirationMinutes(int jwtExpirationMinutes) {
        this.jwtExpirationMinutes = jwtExpirationMinutes;
    }

    public boolean isAllowRegistration() {
        return allowRegistration;
    }

    public void setAllowRegistration(boolean allowRegistration) {
        this.allowRegistration = allowRegistration;
    }

    public Bootstrap getBootstrap() {
        return bootstrap;
    }

    public HttpRateLimit getHttpRateLimit() {
        return httpRateLimit;
    }

    public static class Bootstrap {
        private boolean enabled = true;
        private String username = "admin";
        private String password = "ChangeMe123!";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class HttpRateLimit {
        private boolean enabled = true;
        /** 已登录用户：每分钟最大请求数（按用户名） */
        private int authenticatedPerMinute = 120;
        /** 匿名（登录/注册等）：每分钟最大请求数（按 IP） */
        private int anonymousPerMinute = 30;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getAuthenticatedPerMinute() {
            return authenticatedPerMinute;
        }

        public void setAuthenticatedPerMinute(int authenticatedPerMinute) {
            this.authenticatedPerMinute = authenticatedPerMinute;
        }

        public int getAnonymousPerMinute() {
            return anonymousPerMinute;
        }

        public void setAnonymousPerMinute(int anonymousPerMinute) {
            this.anonymousPerMinute = anonymousPerMinute;
        }
    }
}

package com.pharmacy.auth;

import com.pharmacy.config.AppConfig;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SessionStore {

    private static final long TTL_MS = AppConfig.getLong("auth.session.ttl_ms", 3_600_000L);
    private static final int TOKEN_BYTES = 32;

    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, Session> sessionsByToken = new ConcurrentHashMap<>();

    public Session createSession(String userName, Set<String> permissions) {
        long now = System.currentTimeMillis();
        long expiresAt = now + TTL_MS;
        String token = generateToken();
        Session session = new Session(token, userName, permissions, now, expiresAt);
        sessionsByToken.put(token, session);
        return session;
    }

    public Session getValidSession(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        Session session = sessionsByToken.get(token);
        if (session == null) {
            return null;
        }
        if (session.isExpired(System.currentTimeMillis())) {
            sessionsByToken.remove(token);
            return null;
        }
        return session;
    }

    public void revoke(String token) {
        if (token != null) {
            sessionsByToken.remove(token);
        }
    }

    private String generateToken() {
        byte[] buf = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(buf);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
    }
}


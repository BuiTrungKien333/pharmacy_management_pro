package com.pharmacy.auth;

import java.util.Set;

public record Session(String token, String username, Set<String> permissions, long issuedAtMs, long expiresAtMs) {
    public boolean isExpired(long nowMs) {
        return nowMs >= expiresAtMs;
    }
}


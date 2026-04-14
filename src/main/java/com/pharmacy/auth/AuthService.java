package com.pharmacy.auth;

import com.pharmacy.dto.request.LoginRequest;
import com.pharmacy.entity.Account;
import com.pharmacy.persistence.JpaTransactionTemplate;
import com.pharmacy.repository.AuthorizationRepository;
import com.pharmacy.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Slf4j
@RequiredArgsConstructor
public class AuthService {

    private final AccountRepository accountRepository;
    private final AuthorizationRepository authorizationRepository;
    private final SessionStore sessionStore;

    public Session login(LoginRequest request) {
        if (request == null || request.getUsername() == null || request.getPassword() == null) {
            return null;
        }
        String userName = request.getUsername().trim();
        if (userName.isEmpty()) {
            return null;
        }

        return JpaTransactionTemplate.execute(em -> {
            Account account = accountRepository.findByUsername(em, userName);
            if (account == null) {
                log.info("event=auth_failed reason=user_not_found userName={}", userName);
                return null;
            }
            if (account.isAccountLocked()) {
                log.info("event=auth_failed reason=account_locked userName={}", userName);
                return null;
            }
            boolean ok = PasswordHasher.matches(request.getPassword(), account.getPassword());
            if (!ok) {
                log.info("event=auth_failed reason=invalid_password userName={}", userName);
                return null;
            }

            Set<String> permissions = authorizationRepository.findPermissionKeysForUser(em, userName);
            Session session = sessionStore.createSession(userName, permissions);

            log.info("event=auth_success userName={} permissionCount={} expiresAtMs={}",
                    userName, permissions.size(), session.expiresAtMs());

            return session;
        });
    }
}


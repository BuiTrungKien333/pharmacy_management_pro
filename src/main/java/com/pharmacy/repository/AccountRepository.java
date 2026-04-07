package com.pharmacy.repository;

import com.pharmacy.entity.Account;
import jakarta.persistence.EntityManager;

public class AccountRepository {

    public Account findByUsername(EntityManager em, String username) {
        return em.find(Account.class, username);
    }
}


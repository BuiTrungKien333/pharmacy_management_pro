package com.pharmacy.repository;

import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AuthorizationRepository {

    public boolean userHasPermission(EntityManager em, String userName, String permissionKey) {
        Long count = em.createQuery(
                        "select count(e) " +
                                "from Employee e " +
                                "join e.roles r " +
                                "join r.permissions p " +
                                "where e.employeeCode = :userName and p.permissionKey = :permissionKey",
                        Long.class)
                .setParameter("userName", userName)
                .setParameter("permissionKey", permissionKey)
                .setMaxResults(1)
                .getSingleResult();
        return count != null && count > 0;
    }

    public Set<String> findPermissionKeysForUser(EntityManager em, String userName) {
        List<String> keys = em.createQuery(
                        "select distinct p.permissionKey " +
                                "from Employee e " +
                                "join e.roles r " +
                                "join r.permissions p " +
                                "where e.employeeCode = :userName",
                        String.class)
                .setParameter("userName", userName)
                .getResultList();

        return keys.stream()
                .filter(k -> k != null && !k.isBlank())
                .collect(Collectors.toUnmodifiableSet());
    }
}


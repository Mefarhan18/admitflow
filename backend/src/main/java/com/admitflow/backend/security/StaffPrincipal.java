package com.admitflow.backend.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

public class StaffPrincipal extends User {

    private final Long userId;
    private final Long institutionId;

    public StaffPrincipal(
            Long userId,
            Long institutionId,
            String username,
            String passwordHash,
            String role,
            boolean enabled) {

        super(
            username,
            passwordHash,
            enabled,
            true,
            true,
            true,
            List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );

        this.userId = userId;
        this.institutionId = institutionId;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getInstitutionId() {
        return institutionId;
    }
}
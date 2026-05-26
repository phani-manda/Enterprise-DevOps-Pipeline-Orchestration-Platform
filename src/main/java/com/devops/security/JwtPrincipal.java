package com.devops.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Data
@AllArgsConstructor
public class JwtPrincipal {

    private UUID userId;
    private String username;
    private String role;

    public boolean hasRole(String role) {
        return this.role.equals(role);
    }

    public boolean hasAnyRole(String... roles) {
        for (String r : roles) {
            if (this.role.equals(r)) return true;
        }
        return false;
    }
}

package com.example.bankcards.dto;

public record ChangeUserRoleRequest(
        String role   // "ROLE_ADMIN" или "ROLE_USER"
) {}

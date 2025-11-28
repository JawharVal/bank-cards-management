package com.example.bankcards.controller;

import com.example.bankcards.dto.ChangeUserRoleRequest;
import com.example.bankcards.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> changeRole(
            @PathVariable Long id,
            @RequestBody ChangeUserRoleRequest request
    ) {
        userService.changeRole(id, request.role());
        return ResponseEntity.ok().build();
    }
}

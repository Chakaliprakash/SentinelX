package com.sentinelx.auth.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.sentinelx.auth.dto.UserSummary;
import com.sentinelx.auth.service.UserManagementService;

@RestController
@RequestMapping("/api/v1/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserManagementController {
    private final UserManagementService users;

    public UserManagementController(UserManagementService users) {
        this.users = users;
    }

    @GetMapping
    public Page<UserSummary> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return users.list(page, size);
    }

    @PatchMapping("/{id}/role")
    public UserSummary changeRole(@PathVariable long id,
                                  @RequestBody ChangeRoleRequest request,
                                  Authentication authentication) {
        return users.changeRole(id, request.role(), authentication.getName());
    }

    public record ChangeRoleRequest(String role) {}
}

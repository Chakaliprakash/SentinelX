package com.sentinelx.auth.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sentinelx.audit.service.AuditLogService;
import com.sentinelx.auth.dto.UserSummary;
import com.sentinelx.auth.model.Role;
import com.sentinelx.auth.model.RoleName;
import com.sentinelx.auth.model.User;
import com.sentinelx.auth.repository.RoleRepository;
import com.sentinelx.auth.repository.UserRepository;

@Service
public class UserManagementService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final AuditLogService audit;

    public UserManagementService(UserRepository users, RoleRepository roles,
                                 AuditLogService audit) {
        this.users = users;
        this.roles = roles;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public Page<UserSummary> list(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
        }
        return users.findAll(PageRequest.of(page, size,
                Sort.by(Sort.Direction.ASC, "fullName"))).map(UserSummary::from);
    }

    @Transactional
    public UserSummary changeRole(long userId, String requestedRole, String adminEmail) {
        if (requestedRole == null || requestedRole.isBlank()) {
            throw new IllegalArgumentException("Role is required");
        }

        RoleName roleName;
        try {
            roleName = RoleName.valueOf(requestedRole.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Role must be ADMIN, ANALYST or VIEWER");
        }

        User user = users.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Role currentRole = user.getRoles().stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("User has no assigned role"));

        if (user.getEmail().equalsIgnoreCase(adminEmail) && roleName != RoleName.ADMIN) {
            throw new IllegalArgumentException("An administrator cannot demote their own account");
        }

        if (currentRole.getName() == RoleName.ADMIN && roleName != RoleName.ADMIN
                && users.countActiveUsersWithRole(RoleName.ADMIN) <= 1) {
            throw new IllegalArgumentException("The last active ADMIN cannot be demoted");
        }

        if (currentRole.getName() == roleName) {
            return UserSummary.from(user);
        }

        Role nextRole = roles.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("Requested role is not initialized"));
        user.setRole(nextRole);
        User saved = users.save(user);
        audit.record(adminEmail, "USER_ROLE_CHANGED", "USER", saved.getId(),
                currentRole.getName() + " -> " + roleName);
        return UserSummary.from(saved);
    }
}

package com.sentinelx.auth.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.sentinelx.audit.service.AuditLogService;
import com.sentinelx.auth.model.Role;
import com.sentinelx.auth.model.RoleName;
import com.sentinelx.auth.model.User;
import com.sentinelx.auth.repository.RoleRepository;
import com.sentinelx.auth.repository.UserRepository;

class UserManagementServiceTest {
    private UserRepository users;
    private RoleRepository roles;
    private AuditLogService audit;
    private UserManagementService service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        roles = mock(RoleRepository.class);
        audit = mock(AuditLogService.class);
        service = new UserManagementService(users, roles, audit);
    }

    @Test
    void changesViewerToAnalystAndWritesAuditRecord() {
        User user = new User("Demo User", "demo@example.com", "hash",
                new Role(RoleName.VIEWER));
        ReflectionTestUtils.setField(user, "id", 7L);
        Role analyst = new Role(RoleName.ANALYST);
        when(users.findById(7L)).thenReturn(Optional.of(user));
        when(roles.findByName(RoleName.ANALYST)).thenReturn(Optional.of(analyst));
        when(users.save(user)).thenReturn(user);

        var result = service.changeRole(7L, "analyst", "admin@example.com");

        assertEquals(java.util.List.of("ANALYST"), result.roles());
        verify(audit).record("admin@example.com", "USER_ROLE_CHANGED",
                "USER", 7L, "VIEWER -> ANALYST");
    }

    @Test
    void preventsDemotingTheLastActiveAdmin() {
        User user = new User("Admin User", "admin@example.com", "hash",
                new Role(RoleName.ADMIN));
        when(users.findById(1L)).thenReturn(Optional.of(user));
        when(users.countActiveUsersWithRole(RoleName.ADMIN)).thenReturn(1L);

        assertThrows(IllegalArgumentException.class,
                () -> service.changeRole(1L, "VIEWER", "owner@example.com"));
        verify(users, never()).save(any());
    }

    @Test
    void preventsAnAdminFromDemotingTheirOwnAccount() {
        User user = new User("Admin User", "admin@example.com", "hash",
                new Role(RoleName.ADMIN));
        when(users.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(IllegalArgumentException.class,
                () -> service.changeRole(1L, "ANALYST", "admin@example.com"));
        verify(users, never()).save(any());
    }

    @Test
    void rejectsUnknownRoles() {
        assertThrows(IllegalArgumentException.class,
                () -> service.changeRole(1L, "ROOT", "admin@example.com"));
    }
}

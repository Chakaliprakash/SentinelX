package com.sentinelx.auth.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.sentinelx.auth.model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sentinelx.auth.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);

    @Query("select count(distinct u.id) from User u join u.roles r where r.name = :roleName and u.status = 'ACTIVE'")
    long countActiveUsersWithRole(@Param("roleName") RoleName roleName);
}
package com.gamestore.users.repository;

import com.gamestore.users.entity.User;
import com.gamestore.users.entity.UserRole;
import com.gamestore.users.entity.UserStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, UUID id);

    List<User> findByRole(UserRole role);

    List<User> findByRoleAndStatus(
        UserRole role,
        UserStatus status
    );

    long countByRoleAndStatus(
        UserRole role,
        UserStatus status
    );
}
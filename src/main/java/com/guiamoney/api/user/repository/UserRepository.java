package com.guiamoney.api.user.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.guiamoney.api.user.domain.User;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByExternalAuthUserId(String externalAuthUserId);
}


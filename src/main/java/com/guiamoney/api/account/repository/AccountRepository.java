package com.guiamoney.api.account.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.guiamoney.api.account.domain.Account;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    Page<Account> findByUserId(UUID userId, Pageable pageable);

    Optional<Account> findByIdAndUserId(UUID id, UUID userId);
}

package com.rs.payments.wallet.repository;

import java.util.UUID;
import com.rs.payments.wallet.model.User;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByUsername(@NotBlank String username);

    boolean existsByEmail(@NotBlank String email);
}
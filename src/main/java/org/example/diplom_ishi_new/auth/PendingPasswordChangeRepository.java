package org.example.diplom_ishi_new.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PendingPasswordChangeRepository extends JpaRepository<PendingPasswordChange, Long> {
    Optional<PendingPasswordChange> findByUserId(Long userId);
}

package org.example.diplom_ishi_new.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PendingTeacherCreationRepository extends JpaRepository<PendingTeacherCreation, Long> {
    Optional<PendingTeacherCreation> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}

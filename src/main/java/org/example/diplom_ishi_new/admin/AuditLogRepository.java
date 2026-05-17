package org.example.diplom_ishi_new.admin;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findTop12ByOrderByCreatedAtDesc();
}

package org.example.diplom_ishi_new.admin;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String actorUsername, String action, String details) {
        auditLogRepository.save(new AuditLog(actorUsername, action, details, LocalDateTime.now()));
    }

    public List<AuditLog> getLatestLogs() {
        return auditLogRepository.findTop12ByOrderByCreatedAtDesc();
    }

    @Transactional
    public void clearAll() {
        auditLogRepository.deleteAll();
    }
}

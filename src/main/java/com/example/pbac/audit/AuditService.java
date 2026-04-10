package com.example.pbac.audit;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.example.pbac.domain.model.AccessDecision;
import com.example.pbac.domain.model.AuditLog;
import com.example.pbac.domain.repository.AuditLogRepository;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void logDecision(Long userId, Long resourceId, String action, AccessDecision decision) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(userId);
        auditLog.setResourceId(resourceId);
        auditLog.setAction(action);
        auditLog.setDecision(decision);
        auditLog.setTimestamp(Instant.now());
        auditLogRepository.save(auditLog);
    }

    public List<AuditLog> getRecentLogs(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 500));
        return auditLogRepository.findAllByOrderByTimestampDesc(PageRequest.of(0, safeLimit));
    }
}

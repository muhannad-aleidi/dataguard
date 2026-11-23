package com.muhannad.dataguard.service;

import com.muhannad.dataguard.model.AuditLog;
import com.muhannad.dataguard.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    public void log(String action, String entityType, Long entityId, String details) {
        repository.save(new AuditLog(currentUser(), action, entityType, entityId, details));
    }

    public List<AuditLog> latest() {
        return repository.findTop100ByOrderByTimestampDesc();
    }

    public static String currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "system";
    }
}

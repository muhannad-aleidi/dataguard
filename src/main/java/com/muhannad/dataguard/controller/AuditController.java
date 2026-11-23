package com.muhannad.dataguard.controller;

import com.muhannad.dataguard.model.AuditLog;
import com.muhannad.dataguard.service.AuditService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditController {

    private final AuditService service;

    public AuditController(AuditService service) {
        this.service = service;
    }

    /** The 100 most recent audit entries (admin only). */
    @GetMapping
    public List<AuditLog> latest() {
        return service.latest();
    }
}

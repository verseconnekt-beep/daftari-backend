package com.dennis.pesa.features.transactions.service;

import com.dennis.pesa.models.AuditLog;
import com.dennis.pesa.models.Business;
import com.dennis.pesa.models.UserEntity;
import com.dennis.pesa.models.enums.AuditAction;
import com.dennis.pesa.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public void log(Business business, UserEntity user, String entityType, Long entityId, AuditAction action, Map<String, Object> changes) {
        AuditLog log = new AuditLog();
        log.setBusiness(business);
        log.setUser(user);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setAction(action);
        log.setChanges(changes == null ? Map.of() : changes);
        auditLogRepository.save(log);
    }
}

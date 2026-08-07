package com.dennis.pesa.features.transactions.service;

import com.dennis.pesa.models.AuditLog;
import com.dennis.pesa.models.Business;
import com.dennis.pesa.models.UserEntity;
import com.dennis.pesa.models.enums.AuditAction;
import com.dennis.pesa.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public void log(Business business, UserEntity user, String entityType, Long entityId, AuditAction action, Map<String, Object> changes) {
        log.debug("Audit log write requested: businessId={}, userId={}, entityType={}, entityId={}, action={}",
                business == null ? null : business.getId(),
                user == null ? null : user.getId(),
                entityType,
                entityId,
                action);
        AuditLog auditLog = new AuditLog();
        auditLog.setBusiness(business);
        auditLog.setUser(user);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setAction(action);
        auditLog.setChanges(changes == null ? Map.of() : changes);
        auditLogRepository.save(auditLog);
        log.debug("Audit log persisted: entityType={}, entityId={}, action={}", entityType, entityId, action);
    }
}

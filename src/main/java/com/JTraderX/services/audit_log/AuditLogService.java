package com.JTraderX.services.audit_log;

import com.JTraderX.domain.AuditLogAction;

public interface AuditLogService {
    void log(String actorId, String actorEmail, AuditLogAction action,
             String targetId, String targetType, String description, String ipAddress);
    String getClientIp();
}

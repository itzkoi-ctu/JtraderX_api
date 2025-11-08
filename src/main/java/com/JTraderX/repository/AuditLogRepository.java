package com.JTraderX.repository;

import com.JTraderX.domain.AuditLogAction;
import com.JTraderX.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    Page<AuditLog> findByTargetId(String targetId, Pageable pageable);
    Page<AuditLog> findByTargetType(String targetType, Pageable pageable);
    Page<AuditLog> findByTargetIdAndAction(String targetId, AuditLogAction action, Pageable pageable);
    Page<AuditLog> findByActorEmail(String actorEmail, Pageable pageable);
    Page<AuditLog> findByAction(AuditLogAction action, Pageable pageable);
    Page<AuditLog> findByActorEmailAndAction(String actorEmail, AuditLogAction action, Pageable pageable);
    Page<AuditLog> findByActorEmailAndActionAndTargetId(String actorEmail, AuditLogAction action, String targetId, Pageable pageable);

}



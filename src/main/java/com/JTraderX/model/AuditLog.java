package com.JTraderX.model;


import com.JTraderX.domain.AuditLogAction;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String actorId;
    private String actorEmail;

    @Enumerated(EnumType.STRING)
    private AuditLogAction action;
    private String targetId;

    private String targetType;
    private String description;
    private String ipAddress;

    private LocalDateTime timestamp;
}


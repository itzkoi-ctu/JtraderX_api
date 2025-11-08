package com.JTraderX.controller;

import com.JTraderX.domain.AccountStatus;
import com.JTraderX.domain.AuditLogAction;
import com.JTraderX.domain.WithdrawStatus;
import com.JTraderX.model.AuditLog;
import com.JTraderX.model.Withdraw;
import com.JTraderX.repository.AuditLogRepository;
import com.JTraderX.response.ApiResponse;
import com.JTraderX.response.UserResponse;
import com.JTraderX.services.admin.AdminService;
import com.JTraderX.services.user.UserService;
import com.JTraderX.services.withdraw.WithdrawService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/admin")
@RequiredArgsConstructor
public class AdminController {
    private final UserService userService;
    private final WithdrawService withdrawService;
    private final AdminService adminService;
    private final AuditLogRepository auditLogRepo;


    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false)String accountStatus
            ){

        Page<UserResponse> responses= userService.getUsersAdmin(page,size,search,AccountStatus.fromString(accountStatus));

        return ResponseEntity.ok(new ApiResponse<>(200, "All users", responses));

    }

    @GetMapping("/withdraw/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<Withdraw>>> getAllWithdraws(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) WithdrawStatus status
    )

    {
        Page<Withdraw> withdraws= withdrawService.getAllWithdrawsRequest(page, size, search, status);
        return ResponseEntity.ok(new ApiResponse<>(200, "All withdraw requests", withdraws));
    }

    @PostMapping("/withdraw/proceed")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Withdraw>> proceedWithdraw(
            @RequestParam Long withdrawId,
            @RequestParam boolean accept) throws Exception {
        try {
            Withdraw withdraw = withdrawService.proceedWithWithdraw(withdrawId, accept);
            String msg = accept ? "Withdraw request accepted" : "Withdraw request declined";
            return ResponseEntity.ok(new ApiResponse<>(200, msg, withdraw));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(400).body(new ApiResponse<>(400, e.getMessage(), null));
        }
    }
    @PatchMapping("/user/{userId}/lock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> lockUser(@PathVariable String userId) {
        String response= adminService.lockAccount(userId);

        return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "User account locked", response));
    }

    @PatchMapping("/user/{userId}/unlock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> unlockUser(@PathVariable String userId) {
        String response= adminService.unlockAccount(userId);
        return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "User account unlocked", response));
    }


    @GetMapping("/user/{userId}/logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> getUserLogs(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String action
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());

        Page<AuditLog> logs;
        if (action != null && !action.isBlank()) {
            try{
                System.out.println("Audit Type: "+ action);
                AuditLogAction actionQuery= AuditLogAction.fromString(action);
                logs = auditLogRepo.findByTargetIdAndAction(userId, actionQuery, pageable);
            } catch (IllegalArgumentException e) {
                logs = auditLogRepo.findByTargetId(userId, pageable);
            }

        } else {
            logs = auditLogRepo.findByTargetId(userId, pageable);
        }

        return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "Action log of user with ID: "+ userId, logs));
    }

    @GetMapping("/logs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> getAllLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String actorEmail,
            @RequestParam(required = false) String targetId,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) String action
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<AuditLog> logs;
        System.out.println("action "+ action);
        AuditLogAction actionEnum = null;
        if (action != null) {
            String trimmedAction = action.trim();
            if (!trimmedAction.isEmpty() && !"null".equalsIgnoreCase(trimmedAction)) {
                try {
                    actionEnum = AuditLogAction.fromString(trimmedAction);
                } catch (IllegalArgumentException e) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid action: " + trimmedAction);
                }
            }
        }




        if (actorEmail != null && actionEnum != null && targetId != null) {
            logs = auditLogRepo.findByActorEmailAndActionAndTargetId(actorEmail, actionEnum, targetId, pageable);
        } else if (actorEmail != null && actionEnum != null) {
            logs = auditLogRepo.findByActorEmailAndAction(actorEmail, actionEnum, pageable);
        } else if (actorEmail != null) {
            logs = auditLogRepo.findByActorEmail(actorEmail, pageable);
        } else if (actionEnum != null) {
            logs = auditLogRepo.findByAction(actionEnum, pageable);
        } else if (targetId != null) {
            logs = auditLogRepo.findByTargetId(targetId, pageable);
        } else if (targetType!=null) {
            logs = auditLogRepo.findByTargetType(targetType, pageable);

        } else {
            logs = auditLogRepo.findAll(pageable);
        }

        return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "Audit logs", logs));
    }



}

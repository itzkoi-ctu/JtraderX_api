package com.JTraderX.services.admin;


import com.JTraderX.config.user.ShopUserDetails;
import com.JTraderX.domain.AccountStatus;
import com.JTraderX.domain.AuditLogAction;
import com.JTraderX.model.User;
import com.JTraderX.repository.UserRepository;
import com.JTraderX.services.audit_log.AuditLogService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor

public class AdminServiceImpl implements AdminService{
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Override
    public String lockAccount(String userId) {
        User user= userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found!"));

        if(user.getAccountStatus() == AccountStatus.LOCKED){
            return "User already locked";
        }

        user.setAccountStatus(AccountStatus.LOCKED);
        userRepository.save(user);

        ShopUserDetails admin = (ShopUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        auditLogService.log(
                admin.getId(),
                admin.getEmail(),
                AuditLogAction.LOCK_USER,
                userId,
                "User",
                "Admin locked user account",
                auditLogService.getClientIp()
        );


        return "Account of user " + userId+ " has been locked";
    }

    @Override
    public String unlockAccount(String userId) {
        User user= userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found!"));

        if(user.getAccountStatus() == AccountStatus.ACTIVE){
            return "User already active";
        }

        user.setAccountStatus(AccountStatus.ACTIVE);
        ShopUserDetails admin = (ShopUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        auditLogService.log(
                admin.getId(),
                admin.getEmail(),
                AuditLogAction.UNLOCK_USER,
                userId,
                "User",
                "Admin unlocked user account",
                auditLogService.getClientIp()
        );
        userRepository.save(user);
        return "Account of user " + userId+ " has been active";
    }
}

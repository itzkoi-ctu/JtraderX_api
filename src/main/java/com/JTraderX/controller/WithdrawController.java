package com.JTraderX.controller;

import com.JTraderX.model.User;
import com.JTraderX.model.Withdraw;
import com.JTraderX.repository.UserRepository;
import com.JTraderX.response.ApiResponse;
import com.JTraderX.services.CurrentUserService;
import com.JTraderX.services.withdraw.WithdrawService;
import com.stripe.exception.StripeException;
import com.JTraderX.domain.WithdrawStatus;
import com.stripe.model.Account;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("${api.prefix}/withdraw")
public class WithdrawController {

    @Autowired
    private WithdrawService withdrawService;

    @Autowired
    private CurrentUserService currentUserService;
    @Autowired
    private UserRepository userRepository;

    // 1. Người dùng gửi yêu cầu rút tiền
    @PostMapping("/create-request")
    public ResponseEntity<ApiResponse<Withdraw>> requestWithdraw(@RequestParam Long amount) {
        User user = currentUserService.getCurrentUser();
        try {
            Withdraw withdraw = withdrawService.requestWithdraw(BigDecimal.valueOf(amount), user);
            return ResponseEntity.ok(new ApiResponse<>(200, "Withdraw request created", withdraw));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(400).body(new ApiResponse<>(400, e.getMessage(), null));
        }
    }



    // 3. Kiểm tra trạng thái của một yêu cầu rút tiền
    @GetMapping("/status/{withdrawId}")
    public ResponseEntity<ApiResponse<WithdrawStatus>> checkWithdrawStatus(@PathVariable Long withdrawId) throws StripeException {
        Withdraw withdraw = withdrawService.getWithdrawById(withdrawId);
        WithdrawStatus status = withdraw.getStatus();

        if (status == WithdrawStatus.PROCESSING) {
            status = withdrawService.checkStripeTransferStatus(
                    withdraw.getStripeTransferId(), withdrawId
            );
        }

        return ResponseEntity.ok(new ApiResponse<>(200, "Withdraw status checked", status));
    }

    // 4. Lịch sử rút tiền của người dùng
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<Withdraw>>> getUserWithdraws() {
        User user = currentUserService.getCurrentUser();
        List<Withdraw> withdraws = withdrawService.getUserWithdrawsHistory(user);
        return ResponseEntity.ok(new ApiResponse<>(200, "User withdraw history", withdraws));
    }

    // 5. Admin xem tất cả yêu cầu rút tiền
//    @GetMapping("/all")
//    public ResponseEntity<ApiResponse<List<Withdraw>>> getAllWithdraws() {
//        List<Withdraw> withdraws = withdrawService.getAllWithdrawsRequest();
//        return ResponseEntity.ok(new ApiResponse<>(200, "All withdraw requests", withdraws));
//    }

    // 6. Người dùng lấy lại onboarding link để xác minh Stripe
    @GetMapping("/onboarding-link")
    public ResponseEntity<ApiResponse<String>> sendOnboardingLink() throws StripeException {
        User user = currentUserService.getCurrentUser();
        String link = withdrawService.getOrCreateOnboardingLink(user);
        return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "Onboarding link created", link));
    }


    @GetMapping("/check-stripe-status")
    public ResponseEntity<ApiResponse<String>> checkActiveStripeStatus() throws StripeException {
        User user = currentUserService.getCurrentUser();
        String stripeId = user.getStripeAccountId();

        if (stripeId == null) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(400, "No Stripe account associated", null));
        }

        Account account = Account.retrieve(stripeId);
        String stripeStatus = account.getCapabilities().getTransfers(); // "active" or "inactive"

        return ResponseEntity.ok(new ApiResponse<>(200, "Stripe status retrieved", stripeStatus));
    }


    @GetMapping("/refresh-status")

    public ResponseEntity<ApiResponse<String>> refreshStripeStatus() throws StripeException {
        User user = currentUserService.getCurrentUser();


            String message = withdrawService.refreshStripeStatus(user);
            return ResponseEntity.ok(new ApiResponse<>(200, "refresh withdraw status", message));

    }


}

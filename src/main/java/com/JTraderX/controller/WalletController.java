package com.JTraderX.controller;


import com.JTraderX.domain.WalletTransactionType;
import com.JTraderX.model.Order;
import com.JTraderX.model.User;
import com.JTraderX.model.Wallet;
import com.JTraderX.model.WalletTransaction;
import com.JTraderX.request.WalletTransactionRequest;
import com.JTraderX.response.ApiResponse;
import com.JTraderX.response.PaymentOrderResponse;
import com.JTraderX.response.WalletResponse;
import com.JTraderX.response.WalletTransferResponse;
import com.JTraderX.services.order.OrderService;
import com.JTraderX.services.payment.PaymentService;
import com.JTraderX.services.user.UserService;
import com.JTraderX.services.wallet.WalletService;
import com.JTraderX.services.wallet_transaction.WalletTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/wallet")
@RequiredArgsConstructor
public class WalletController {
    private final WalletService walletService;
    private final UserService userService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final WalletTransactionService walletTransactionService;

    @GetMapping("/user")
    public ResponseEntity<ApiResponse<WalletResponse>> getUserWallet(@RequestHeader("Authorization") String jwt) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);

        WalletResponse wallet = walletService.getUserWallet(user);

        return ResponseEntity.ok().body(new ApiResponse<>(HttpStatus.OK.value(), "Wallet of user", wallet));
    }


    @PutMapping("/{receiverWalletId}/transfer")
    public ResponseEntity<ApiResponse<WalletTransferResponse>> walletToWalletTransfer(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long receiverWalletId,
            @RequestBody WalletTransactionRequest request
    ) throws Exception {
        User senderUser = userService.findUserProfileByJwt(jwt);
        WalletTransferResponse response = walletService.walletToWalletTransfer(
                senderUser, receiverWalletId, request
        );
        return ResponseEntity.accepted().body(new ApiResponse<WalletTransferResponse>(HttpStatus.ACCEPTED.value(), "Transfer successfully", response));
    }


    @PutMapping("/order/{orderId}/pay")
    public ResponseEntity<Wallet> payOrderPayment(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long orderId
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);

        Order order = orderService.getOrderById(orderId);

        Wallet wallet = walletService.payOrderPayment(order, user);

        return new ResponseEntity<>(wallet, HttpStatus.ACCEPTED);
    }

    @PutMapping("/deposit")
    public ResponseEntity<ApiResponse> addMoneyToWallet(
            @RequestHeader("Authorization") String jwt,
            @RequestParam(name = "paymentOrderId") Long paymentOrderId
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        PaymentOrderResponse response = paymentService.proceedPaymentOrder(user, paymentOrderId);
        return ResponseEntity.ok(new ApiResponse(HttpStatus.OK.value(), "Add money to wallet successfully", response));
    }

    @GetMapping("/transaction")
    public ResponseEntity<ApiResponse> getWalletTransaction(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String walletTransactionType,
            @RequestHeader("Authorization") String jwt
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        List<WalletTransaction> walletTransactions = walletTransactionService.getWalletTransaction(user, WalletTransactionType.fromString(walletTransactionType));
        return ResponseEntity.ok(new ApiResponse(HttpStatus.OK.value(), "Wallet Transaction", walletTransactions));
    }

}

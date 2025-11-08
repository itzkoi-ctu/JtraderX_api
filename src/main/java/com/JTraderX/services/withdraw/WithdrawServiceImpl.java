package com.JTraderX.services.withdraw;

import com.JTraderX.domain.TransactionType;
import com.JTraderX.domain.WalletTransactionType;
import com.JTraderX.domain.WithdrawStatus;
import com.JTraderX.model.User;
import com.JTraderX.model.Wallet;
import com.JTraderX.model.WalletTransaction;
import com.JTraderX.model.Withdraw;
import com.JTraderX.repository.UserRepository;
import com.JTraderX.repository.WalletRepository;
import com.JTraderX.repository.WalletTransactionRepository;
import com.JTraderX.repository.WithdrawRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.AccountLink;
import com.stripe.model.Transfer;
import com.stripe.param.AccountCreateParams;
import com.stripe.param.AccountLinkCreateParams;
import com.stripe.param.TransferCreateParams;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WithdrawServiceImpl implements WithdrawService {

     private final WithdrawRepository withdrawRepository;
     private  final  WalletRepository walletRepository;
     private final UserRepository userRepository;
     private final WalletTransactionRepository walletTransactionRepository;

    @Override
    public Withdraw requestWithdraw(BigDecimal amount, User user) {
        Wallet wallet = user.getWallet();
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance");
        }

        Withdraw withdraw = new Withdraw();
        withdraw.setAmount(amount);
        withdraw.setUser(user);
        withdraw.setWallet(wallet);
        withdraw.setCreatedAt(LocalDateTime.now());

        // Nếu dưới 10_000 => xử lý luôn
        if (amount.compareTo(new BigDecimal("10000")) < 0) {
            try {
                if (user.getStripeAccountId() == null) {
                    String stripeAccountId = createConnectedAccount(user.getEmail());
                    user.setStripeAccountId(stripeAccountId);
                    userRepository.save(user);
                }

                Account account = Account.retrieve(user.getStripeAccountId());
                String transferStatus = account.getCapabilities().getTransfers();
                if (!"active".equalsIgnoreCase(transferStatus)) {
                    String onboardingLink = createOnboardingLink(user.getStripeAccountId());
                    withdraw.setStatus(WithdrawStatus.WAITING_VERIFICATION);
                    withdrawRepository.save(withdraw);
                    throw new IllegalStateException("Transfers not active. Please complete onboarding: " + onboardingLink);
                }

                // Tạo lệnh chuyển tiền luôn
                String transferId = createStripeTransfer(user.getStripeAccountId(), amount);
                withdraw.setStripeTransferId(transferId);
                withdraw.setStatus(WithdrawStatus.PROCESSING);
                withdraw.setUpdatedAt(LocalDateTime.now());
            } catch (StripeException e) {
                throw new IllegalStateException("Stripe error: " + e.getMessage());
            }

            return withdrawRepository.save(withdraw);
        }

        // Với số tiền >= 10000 => chờ admin duyệt
        withdraw.setStatus(WithdrawStatus.PENDING);
        return withdrawRepository.save(withdraw);
    }


//    @Override
//    public Withdraw requestWithdraw(BigDecimal amount, User user) {
//        Wallet wallet = user.getWallet();
//        if (wallet.getBalance().compareTo(amount) < 0) {
//            throw new IllegalStateException("Insufficient balance");
//        }
//
//        Withdraw withdraw = new Withdraw();
//        withdraw.setAmount(amount);
//        withdraw.setUser(user);
//        withdraw.setWallet(wallet);
//        withdraw.setCreatedAt(LocalDateTime.now());
//
//        // Gán trạng thái mặc định
//        withdraw.setStatus(WithdrawStatus.PENDING);
//
//        try {
//            // Chỉ cần tạo connected account nếu chưa có (chưa cần active transfers)
//            if (user.getStripeAccountId() == null) {
//                String stripeAccountId = createConnectedAccount(user.getEmail());
//                user.setStripeAccountId(stripeAccountId);
//                userRepository.save(user);
//
//                String onboardingLink = createOnboardingLink(stripeAccountId);
//                withdraw.setStatus(WithdrawStatus.WAITING_VERIFICATION);
//                withdrawRepository.save(withdraw);
//                throw new IllegalStateException("Stripe account created. Please verify: " + onboardingLink);
//            } else {
//                Account account = Account.retrieve(user.getStripeAccountId());
//                String transferStatus = account.getCapabilities().getTransfers();
//                if (!"active".equalsIgnoreCase(transferStatus)) {
//                    String onboardingLink = createOnboardingLink(user.getStripeAccountId());
//                    withdraw.setStatus(WithdrawStatus.WAITING_VERIFICATION);
//                    withdrawRepository.save(withdraw);
//                    throw new IllegalStateException("Transfers not active. Please complete onboarding: " + onboardingLink);
//                }
//            }
//        } catch (StripeException e) {
//            throw new IllegalStateException("Stripe error: " + e.getMessage());
//        }
//
//        return withdrawRepository.save(withdraw);
//    }

    @Override
    @Transactional
    public Withdraw proceedWithWithdraw(Long withdrawId, boolean accept) throws Exception {
        Withdraw withdraw = getWithdrawById(withdrawId);

        if (withdraw.getStatus() != WithdrawStatus.PENDING) {
            throw new IllegalStateException("Withdraw request already processed");
        }

        User user = withdraw.getUser();
        BigDecimal withdrawAmount = withdraw.getAmount();

        if (accept) {
            try {
                ensureStripeAccount(user);
                String transferId = createStripeTransfer(user.getStripeAccountId(), withdrawAmount);
                withdraw.setStripeTransferId(transferId);
                withdraw.setStatus(WithdrawStatus.PROCESSING);
            } catch (IllegalStateException e) {
                withdraw.setStatus(WithdrawStatus.WAITING_VERIFICATION);
                withdraw.setUpdatedAt(LocalDateTime.now());
                withdrawRepository.save(withdraw);
                throw new IllegalStateException("User must complete Stripe onboarding. " + e.getMessage());
            }
        } else {
            withdraw.setStatus(WithdrawStatus.DECLINED);
        }

        withdraw.setUpdatedAt(LocalDateTime.now());
        return withdrawRepository.save(withdraw);
    }

    @Override
    public List<Withdraw> getUserWithdrawsHistory(User user) {
        return withdrawRepository.findByUserId(user.getId());
    }

    @Override
    public Page<Withdraw> getAllWithdrawsRequest(int page, int size, String search, WithdrawStatus withdrawStatus) {
        Pageable pageable= PageRequest.of(page, size, Sort.by("createdAt").descending());
        return withdrawRepository.findAllWithFilters(search, withdrawStatus, pageable);
    }


    @Override
    public Withdraw getWithdrawById(Long withdrawId) {
        return withdrawRepository.findById(withdrawId)
                .orElseThrow(() -> new EntityNotFoundException("Withdraw not found!"));
    }

    @Override
    @Transactional
    public String createConnectedAccount(String email) throws StripeException {
        AccountCreateParams params = AccountCreateParams.builder()
                .setCountry("US")
                .setType(AccountCreateParams.Type.EXPRESS)
                .setEmail(email)
                .setCapabilities(
                        AccountCreateParams.Capabilities.builder()
                                .setCardPayments(AccountCreateParams.Capabilities.CardPayments.builder().setRequested(true).build())
                                .setTransfers(AccountCreateParams.Capabilities.Transfers.builder().setRequested(true).build())
                                .build())
                .build();
        Account account = Account.create(params);
        return account.getId();
    }

    @Override
    public String createStripeTransfer(String connectedAccountId, BigDecimal amount) throws StripeException {
        TransferCreateParams params = TransferCreateParams.builder()
                .setAmount(amount.multiply(BigDecimal.valueOf(100)).longValue())
                .setCurrency("usd")
                .setDestination(connectedAccountId)
                .setDescription("Withdraw to account: " + connectedAccountId)
                .build();
        return Transfer.create(params).getId();
    }

    private void ensureStripeAccount(User user) throws StripeException {
        if (user.getStripeAccountId() == null) {
            String stripeAccountId = createConnectedAccount(user.getEmail());
            user.setStripeAccountId(stripeAccountId);
            userRepository.save(user);
            String onboardingLink = createOnboardingLink(stripeAccountId);
            throw new IllegalStateException("Stripe account created but not verified. Complete onboarding: " + onboardingLink);
        }

        Account account = Account.retrieve(user.getStripeAccountId());

        String transferStatus = account.getCapabilities().getTransfers();
        if (!"active".equalsIgnoreCase(transferStatus)) {
            String onboardingLink = createOnboardingLink(user.getStripeAccountId());
            throw new IllegalStateException("Transfers capability is not active (current: " + transferStatus +
                    "). Complete onboarding: " + onboardingLink);
        }
    }

    @Override
    @Transactional
    public WithdrawStatus checkStripeTransferStatus(String transferId, Long withdrawId) throws StripeException {
        Transfer transfer = Transfer.retrieve(transferId);
        Withdraw withdraw = getWithdrawById(withdrawId);

        if (transfer.getDestinationPayment() == null) {
            withdraw.setStatus(WithdrawStatus.DECLINED);
        } else {
            withdraw.setStatus(WithdrawStatus.SUCCESS);
            Wallet wallet = withdraw.getUser().getWallet();
            wallet.setBalance(wallet.getBalance().subtract(withdraw.getAmount()));

            WalletTransaction walletTransaction= new WalletTransaction();
            walletTransaction.setTransactionType(TransactionType.OUT);
            walletTransaction.setWalletTransactionType(WalletTransactionType.WITHDRAW);
            walletTransaction.setTimestamp(LocalDateTime.now());
            walletTransaction.setWallet(wallet);
            walletTransaction.setAmount(withdraw.getAmount().doubleValue());
            walletTransaction.setContent("Withdraw: "+ withdraw.getAmount());

            walletTransactionRepository.save(walletTransaction);
            walletRepository.save(wallet);
        }

        withdraw.setUpdatedAt(LocalDateTime.now());
        withdrawRepository.save(withdraw);
        return withdraw.getStatus();
    }

    @Override
    public String createOnboardingLink(String accountId) throws StripeException {
        AccountLinkCreateParams params = AccountLinkCreateParams.builder()
                .setAccount(accountId)
                .setRefreshUrl("http://localhost:5173/waiting-for-verify-stripe-account")
                .setReturnUrl("http://localhost:5173/waiting-for-verify-stripe-account")
                .setType(AccountLinkCreateParams.Type.ACCOUNT_ONBOARDING)
                .build();
        return AccountLink.create(params).getUrl();
    }

    @Override
    public String getOrCreateOnboardingLink(User user) throws StripeException {
        String accountId = user.getStripeAccountId();

        if (accountId == null) {
            accountId = createConnectedAccount(user.getEmail());
            user.setStripeAccountId(accountId);
            userRepository.save(user);
        }

        return createOnboardingLink(accountId);
    }


    @Transactional
    @Override
    public String refreshStripeStatus(User user) throws StripeException {
        String stripeId = user.getStripeAccountId();

        if (stripeId == null) {
            throw new IllegalStateException("No Stripe account associated.");
        }

        Account account = Account.retrieve(stripeId);
        String transferStatus = account.getCapabilities().getTransfers();

        if ("active".equalsIgnoreCase(transferStatus)) {
            List<Withdraw> waitingList = withdrawRepository.findByUserIdAndStatus(user.getId(), WithdrawStatus.WAITING_VERIFICATION);
            for (Withdraw w : waitingList) {
                w.setStatus(WithdrawStatus.PENDING);
                w.setUpdatedAt(LocalDateTime.now());
            }
            withdrawRepository.saveAll(waitingList);
            return "Stripe verified. Withdraw requests updated to PENDING.";
        } else {
            throw new IllegalStateException("Stripe account is not fully verified yet.");
        }
    }

}

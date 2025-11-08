package com.JTraderX.services.wallet;


import com.JTraderX.config.user.ShopUserDetails;
import com.JTraderX.domain.*;
import com.JTraderX.exception.AppException;
import com.JTraderX.model.Order;
import com.JTraderX.model.User;
import com.JTraderX.model.Wallet;
import com.JTraderX.repository.OrderRepository;
import com.JTraderX.repository.WalletRepository;
import com.JTraderX.model.WalletTransaction;
import com.JTraderX.repository.WalletTransactionRepository;
import com.JTraderX.request.WalletTransactionRequest;
import com.JTraderX.response.WalletResponse;
import com.JTraderX.response.WalletTransferResponse;
import com.JTraderX.services.EmailService;
import com.JTraderX.services.audit_log.AuditLogService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService{
    private static final Logger log = LoggerFactory.getLogger(WalletServiceImpl.class);
    private final WalletRepository walletRepository;
    private final ModelMapper modelMapper;
    private final OrderRepository orderRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    @Override
    public WalletResponse getUserWallet(User user) {

        Wallet wallet= findWalletByUser(user);


        return convertToWalletResponse(wallet);
    }

    public Wallet findWalletByUser(User user){
        return walletRepository.findByUserId(user.getId())
                .orElseGet(() -> createAndSaveNewWallet(user));
    }
    private Wallet createAndSaveNewWallet(User user) {
        Wallet wallet = new Wallet();
        wallet.setUser(user);
        return walletRepository.save(wallet);
    }


    @Override
    public Wallet addBalance(Wallet wallet, Long money) {
        BigDecimal balance = wallet.getBalance();
        BigDecimal newBalance = balance.add(BigDecimal.valueOf(money));
        wallet.setBalance(newBalance);
        return walletRepository.save(wallet);
    }

    @Override
    public Wallet findWalletById(Long id) throws Exception {
        Optional<Wallet> wallet = walletRepository.findById(id);
        if(wallet.isPresent()){
            return wallet.get();
        }

        throw new Exception("Wallet not found!");
    }



    @Transactional
    @Override
    public WalletTransferResponse walletToWalletTransfer(User sender, Long receiverWalletId, WalletTransactionRequest request) throws Exception {
        if(!passwordEncoder.matches(request.getPassword(), sender.getPassword())){
            throw new AppException(ErrorCode.InvalidPassword);

        }

        Wallet senderWallet = Optional.ofNullable(findWalletByUser(sender))
                .orElseThrow(() -> new EntityNotFoundException("Wallet of sender not found!"));
        Wallet receiverWallet = Optional.ofNullable(findWalletById(receiverWalletId))
                .orElseThrow(() -> new EntityNotFoundException("Wallet of receiver not found!"));
        BigDecimal amount = request.getAmount();
        String transferId= UUID.randomUUID().toString();
        validateTransfer(sender, receiverWallet, amount);

        senderWallet.setBalance(senderWallet.getBalance().subtract(amount));
        receiverWallet.setBalance(receiverWallet.getBalance().add(amount));

        LocalDateTime now = LocalDateTime.now();

        WalletTransaction senderTx = createTransaction(
                senderWallet, transferId,TransactionType.OUT, WalletTransactionType.WALLET_TRANSFER,
                amount, sender.getId(), receiverWallet.getUser().getId(), request.getContent(), now
        );

        WalletTransaction receiverTx = createTransaction(
                receiverWallet, transferId, TransactionType.IN, WalletTransactionType.WALLET_TRANSFER,
                amount, sender.getId(), receiverWallet.getUser().getId(),
                "Received from " + sender.getFullName() + ", Content: " + request.getContent(), now
        );

        // Save
        walletRepository.save(senderWallet);
        walletRepository.save(receiverWallet);
        walletTransactionRepository.save(senderTx);
        walletTransactionRepository.save(receiverTx);

        // Notify qua email
        notifyTransferViaEmail(sender, receiverWallet.getUser(), amount, request.getContent());



        auditLogService.log(
                sender.getId(),
                sender.getEmail(),
                AuditLogAction.TRANSFER,
                sender.getId()
                ,
                "Receiver",
                "User with ID: "+sender.getId()+" transferred money to user with ID: "+ receiverWallet.getUser().getId(),
                auditLogService.getClientIp()
        );

        // Build response
        WalletTransferResponse responseDTO = new WalletTransferResponse();
        responseDTO.setSenderId(sender.getId());
        responseDTO.setSenderName(sender.getFullName());
        responseDTO.setReceiverId(receiverWallet.getUser().getId());
        responseDTO.setReceiverName(receiverWallet.getUser().getFullName());
        responseDTO.setAmount(amount);
        responseDTO.setContent(request.getContent());
        responseDTO.setDate(now);
        responseDTO.setSenderBalanceAfter(senderWallet.getBalance());

        return responseDTO;
    }



    @Override
    @Transactional
    public Wallet payOrderPayment(Order order, User user) throws Exception {
        Wallet wallet = findWalletByUser(user);

        if (order.getStatus() == OrderStatus.SUCCESS){
            throw new Exception("Order has been success");
        };

        if(order.getOrderType().equals(OrderType.BUY)){
            BigDecimal newBalance = wallet.getBalance().subtract(order.getPrice());

            if(newBalance.compareTo(BigDecimal.ZERO) < 0){
                throw new AppException(ErrorCode.InsufficientFunds);
            }
            wallet.setBalance(newBalance);
        }
        else if(order.getOrderType().equals(OrderType.SELL)){
            BigDecimal newBalance = wallet.getBalance().add(order.getPrice());
            wallet.setBalance(newBalance);
        }
        order.setStatus(OrderStatus.SUCCESS);
        orderRepository.save(order);
        walletRepository.save(wallet);

        return wallet;
    }

    WalletResponse convertToWalletResponse(Wallet wallet){
        return  modelMapper.map(wallet, WalletResponse.class);


    }

    private void validateTransfer(User sender, Wallet receiverWallet, BigDecimal amount) {
        if (receiverWallet.getUser().getId().equals(sender.getId())) {
            throw new AppException(ErrorCode.InvalidReceiver);
        }
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            throw new AppException(ErrorCode.TransferZeroAmount);
        }

        Wallet senderWallet = findWalletByUser(sender);
        if (senderWallet.getBalance().compareTo(amount) < 0) {
            throw new AppException(ErrorCode.InsufficientFunds);
        }
    }
    private WalletTransaction createTransaction(Wallet wallet,
                                                String transferId,
                                                TransactionType type,
                                                WalletTransactionType walletType,
                                                BigDecimal amount, String senderId,
                                                String receiverId, String content, LocalDateTime date) {
        WalletTransaction tx = new WalletTransaction();
        tx.setWallet(wallet);
        tx.setTransferId(transferId);
        tx.setTransactionType(type);
        tx.setWalletTransactionType(walletType);
        tx.setAmount(amount.doubleValue());
        tx.setSenderId(senderId);
        tx.setReceiverId(receiverId);
        tx.setContent(content);
        tx.setTimestamp(date);
        return tx;
    }

    private void notifyTransferViaEmail(User sender, User receiver, BigDecimal amount, String content) {
        emailService.sendTransactionEmail(
                sender.getEmail(),
                "JTraderX - You sent " + amount + "$ successfully",
                "You transferred to " + receiver.getFullName() + ".\nMessage: " + content
        );

        emailService.sendTransactionEmail(
                receiver.getEmail(),
                "JTraderX - You received " + amount + "$",
                "You received " + amount + "$ from " + sender.getFullName() +
                        ".\nMessage: " + content
        );
    }


}

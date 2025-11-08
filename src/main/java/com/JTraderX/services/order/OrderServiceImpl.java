package com.JTraderX.services.order;


import com.JTraderX.domain.*;
import com.JTraderX.exception.AppException;
import com.JTraderX.model.*;
import com.JTraderX.repository.OrderItemRepository;
import com.JTraderX.repository.OrderRepository;
import com.JTraderX.repository.WalletTransactionRepository;
import com.JTraderX.services.audit_log.AuditLogService;
import com.JTraderX.services.wallet.WalletService;
import com.JTraderX.services.asset.AssetService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final AssetService assetService;
    private final OrderItemRepository orderItemRepository;
    private final WalletService walletService;
    private final AuditLogService auditLogService;
    private final WalletTransactionRepository walletTransactionRepository;

    @Override
    public Order createOrder(User user, OrderItem orderItem, OrderType orderType) {
        double price = orderItem.getCoin().getCurrentPrice()*orderItem.getQuantity();

        Order order = new Order();
        order.setUser(user);
        order.setOrderItem(orderItem);
        order.setOrderType(orderType);
        order.setPrice(BigDecimal.valueOf(price));
        order.setTimestamp(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        return order;
    }

    @Override
    public Order getOrderById(Long orderId) throws Exception {
        return orderRepository.findById(orderId)
                              .orElseThrow(() -> new Exception("Order not found!"));
    }

    @Override
    public List<Order> getAllOrdersOfUser(String userId, OrderType orderType, String assetSymbol) {
        return orderRepository.findByUserId(userId);
    }

    private OrderItem createOrderItem(Coin coin,
                                      double quantity,
                                      double buyPrice,
                                      double sellPrice) {
        OrderItem orderItem = new OrderItem();
        orderItem.setCoin(coin);
        orderItem.setQuantity(quantity);
        orderItem.setBuyPrice(buyPrice);
        orderItem.setSellPrice(sellPrice);

        return orderItem;
    }

    @Transactional
    public Order buyAsset(Coin coin, double quantity, User user) throws Exception {
        if(quantity <= 0){
            throw new Exception("Quantity should be > 0");
        }
        double buyPrice = coin.getCurrentPrice();

        OrderItem orderItem = createOrderItem(coin,quantity,buyPrice,0);

        Order order = createOrder(user,orderItem,OrderType.BUY);
        orderItem.setOrder(order);

        walletService.payOrderPayment(order,user);

        order.setOrderType(OrderType.BUY);
        Order savedOrder = orderRepository.save(order);

        // create asset
        Asset oldAsset = assetService.findAssetByUserIdAndCoinId
                (
                order.getUser().getId(),
                order.getOrderItem().getCoin().getId()
                );
        if(oldAsset == null){
            assetService.createAsset(user, orderItem.getCoin(),orderItem.getQuantity());
        }
        else {
            assetService.updateAsset(oldAsset.getId(),quantity);
        }

        Wallet wallet= walletService.findWalletByUser(user);
        WalletTransaction walletTransaction1= new WalletTransaction();
        walletTransaction1.setWallet(wallet);
        walletTransaction1.setWalletTransactionType(WalletTransactionType.BUY_ASSET);
        walletTransaction1.setTransactionType(TransactionType.OUT);
        walletTransaction1.setContent("Buy "+coin.getId()+ " ,quantity "+ quantity);
        walletTransaction1.setTimestamp(LocalDateTime.now());
        walletTransaction1.setAmount(buyPrice*quantity);
        walletTransactionRepository.save(walletTransaction1);


        auditLogService.log(
                user.getId(),
                user.getEmail(),
                AuditLogAction.TRADE,
                user.getId()
                ,
                "User",
                "User with ID: "+user.getId()+ " bought "+quantity+ " "+ coin.getName(),
                auditLogService.getClientIp()
        );

        return savedOrder;
    }

    @Transactional
    public Order sellAsset(Coin coin, double quantity, User user) throws Exception {
        if(quantity <= 0){
            throw new Exception("Quantity should be > 0");
        }
        double sellPrice = coin.getCurrentPrice();

        Asset assetToSell = Optional.ofNullable(assetService.findAssetByUserIdAndCoinId( user.getId(), coin.getId() ))
                .orElseThrow(() -> new AppException(ErrorCode.AssetNotFound));

        double buyPrice = assetToSell.getBuyPrice();

        if(assetToSell != null){

            OrderItem orderItem = createOrderItem(coin, quantity, buyPrice, sellPrice);

            Order order = createOrder(user,orderItem,OrderType.SELL);

            orderItem.setOrder(order);

            if(assetToSell.getQuantity() >= quantity){
                order.setOrderType(OrderType.SELL);
                Order saveOrder = orderRepository.save(order);

                walletService.payOrderPayment(order,user);

                Asset updatedAsset = assetService.updateAsset(assetToSell.getId(),-quantity);

                if(updatedAsset.getQuantity() * coin.getCurrentPrice() <= 1){
                    assetService.deleteAsset(updatedAsset.getId());
                }
                Wallet wallet= walletService.findWalletByUser(user);
                WalletTransaction walletTransaction1= new WalletTransaction();
                walletTransaction1.setWallet(wallet);
                walletTransaction1.setWalletTransactionType(WalletTransactionType.SELL_ASSET);
                walletTransaction1.setTransactionType(TransactionType.IN);
                walletTransaction1.setContent("Sell "+assetToSell.getCoin().getId()+ " ,quantity "+ quantity);
                walletTransaction1.setTimestamp(LocalDateTime.now());
                walletTransaction1.setAmount(sellPrice*quantity);
                walletTransactionRepository.save(walletTransaction1);

                return saveOrder;
            }
            throw new Exception("Insufficient quantity to sell!");
        }
        throw new Exception("Asset not found!");
    }

    @Override
    @Transactional
    public Order processOrder(Coin coin, double quantity, OrderType orderType, User user) throws Exception {
       if(orderType.equals(OrderType.BUY)){
           return buyAsset(coin, quantity, user);
       }
       else if(orderType.equals(OrderType.SELL)){
            return sellAsset(coin, quantity, user);
       }
        throw new Exception("Invalid order type!");
    }
}

package com.JTraderX.services.order;

import com.JTraderX.domain.OrderType;
import com.JTraderX.model.Coin;
import com.JTraderX.model.Order;
import com.JTraderX.model.OrderItem;
import com.JTraderX.model.User;

import java.util.List;

public interface OrderService {

    Order createOrder(User user, OrderItem orderItem, OrderType orderType);

    Order getOrderById(Long orderId) throws Exception;

    List<Order> getAllOrdersOfUser(String userId, OrderType orderType, String assetSymbol);

    Order processOrder(Coin coin, double quantity, OrderType orderType, User user) throws Exception;

}

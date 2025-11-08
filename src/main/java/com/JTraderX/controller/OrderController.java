package com.JTraderX.controller;


import com.JTraderX.domain.OrderType;
import com.JTraderX.model.Coin;
import com.JTraderX.model.Order;
import com.JTraderX.model.User;
import com.JTraderX.request.CreateOrderRequest;
import com.JTraderX.response.ApiResponse;
import com.JTraderX.services.coin.CoinService;
import com.JTraderX.services.order.OrderService;
import com.JTraderX.services.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final CoinService coinService;
    private final UserService userService;

//    @Autowired
//    private WalletTransactionService walletTransactionService;



    @PostMapping("/pay")
    public ResponseEntity<ApiResponse> handleOrderRequest(
            @RequestHeader("Authorization") String jwt,
            @RequestBody CreateOrderRequest request
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwt);
        Coin coin = coinService.findById(request.getCoinId());
        Order order = orderService.processOrder(coin, request.getQuantity(), request.getOrderType(),user);
        return ResponseEntity.ok().body(new ApiResponse(HttpStatus.OK.value(), "Order successfully!",order));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Long orderId
    ) throws Exception {
        User user = userService.findUserProfileByJwt(jwtToken);

        Order order = orderService.getOrderById(orderId);
        if(order.getUser().getId().equals(user.getId())){
            return ResponseEntity.ok(order);
        }
        else {
            throw new Exception("You don't have permission to access this order!");
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<Order>>> getAllOrdersForUser (
            @RequestHeader("Authorization") String jwtToken,
            @RequestParam(required = false) OrderType orderType,
            @RequestParam(required = false) String assetSymbol
    ) throws Exception {
        if(jwtToken == null){
            throw new Exception("Token missing!");
        }

        String userId = userService.findUserProfileByJwt(jwtToken).getId();

        List<Order> userOrder = orderService.getAllOrdersOfUser(userId,orderType,assetSymbol);

        return ResponseEntity.ok().body(new ApiResponse<>(HttpStatus.OK.value(),"All orders of user", userOrder ));
    }

}

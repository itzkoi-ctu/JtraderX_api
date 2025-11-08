package com.JTraderX.controller;


import com.JTraderX.model.Coin;
import com.JTraderX.model.User;
import com.JTraderX.model.WatchList;
import com.JTraderX.response.ApiResponse;
import com.JTraderX.services.coin.CoinService;
import com.JTraderX.services.user.UserService;
import com.JTraderX.services.watchlist.WatchlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${api.prefix}/watchlist")
public class WatchlistController {

    @Autowired
    private UserService userService;

    @Autowired
    private CoinService coinService;

    @Autowired
    private WatchlistService watchlistService;

    @GetMapping("/user")
    public ResponseEntity<ApiResponse> getUserWatchlist(@RequestHeader("Authorization") String jwtToken) throws Exception {
        User user = userService.findUserProfileByJwt(jwtToken);
        WatchList watchList = watchlistService.findUserWatchlist(user.getId());

        return ResponseEntity.ok().body(new ApiResponse<>(HttpStatus.OK.value(), "Watchlist of user", watchList));
    }

    @GetMapping("/{watchlistId}")
    public ResponseEntity<WatchList> getWatchListById(
            @PathVariable Long watchlistId
    ) throws Exception {
        WatchList watchList = watchlistService.findById(watchlistId);

        return ResponseEntity.ok(watchList);
    }

    @PatchMapping("/add/coin/{coinId}")
    public ResponseEntity<Coin> addItemToWatchlist(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable String coinId) throws Exception {
        User user = userService.findUserProfileByJwt(jwtToken);
        Coin coin = coinService.findById(coinId);
        Coin addedCoin = watchlistService.addItemToWatchList(coin, user);

        return ResponseEntity.ok(addedCoin);
    }

}

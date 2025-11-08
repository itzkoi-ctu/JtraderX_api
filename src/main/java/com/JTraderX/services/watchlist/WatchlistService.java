package com.JTraderX.services.watchlist;

import com.JTraderX.model.Coin;
import com.JTraderX.model.User;
import com.JTraderX.model.WatchList;

public interface WatchlistService {

    WatchList findUserWatchlist(String userId) throws Exception;

    WatchList createWatchlist(User user);

    WatchList findById(Long id) throws Exception;

    Coin addItemToWatchList(Coin coin, User user) throws Exception;

}

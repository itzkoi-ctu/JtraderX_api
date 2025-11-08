package com.JTraderX.services.watchlist;

import com.JTraderX.model.Coin;
import com.JTraderX.model.User;
import com.JTraderX.model.WatchList;
import com.JTraderX.repository.UserRepository;
import com.JTraderX.repository.WatchlistRepository;
import com.JTraderX.services.user.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WatchlistServiceImpl implements WatchlistService{

    private final WatchlistRepository watchlistRepository;
    private final UserService userService;
    private final UserRepository userRepository;

    @Override
    public WatchList findUserWatchlist(String userId) throws Exception {
        WatchList watchList= Optional.ofNullable(watchlistRepository.findByUserId(userId))
                .orElseGet( () -> {
                    User user= userRepository.findById(userId)
                            .orElseThrow(() -> new EntityNotFoundException("User not found!"));
                    WatchList watchList1= new WatchList();
                    watchList1.setUser(user);
                    return watchList1;
                });

        return watchList;
    }

    @Override
    public WatchList createWatchlist(User user) {
        WatchList watchList = new WatchList();
        watchList.setUser(user);

        return watchlistRepository.save(watchList);
    }

    @Override
    public WatchList findById(Long id) throws Exception {
        Optional<WatchList> watchListOptional = watchlistRepository.findById(id);
        if(watchListOptional.isEmpty()){
            throw new Exception("Watchlist not found!");
        }

        return watchListOptional.get();
    }

    @Override
    public Coin addItemToWatchList(Coin coin, User user) throws Exception {
        WatchList watchList = findUserWatchlist(user.getId());
        if(watchList.getCoins().contains(coin)){
            watchList.getCoins().remove(coin);
        }
        else {
            watchList.getCoins().add(coin);
        }
        watchlistRepository.save(watchList);

        return coin;
    }


}

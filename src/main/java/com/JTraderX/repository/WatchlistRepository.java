package com.JTraderX.repository;

import com.JTraderX.model.WatchList;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WatchlistRepository extends JpaRepository<WatchList, Long> {

    WatchList findByUserId(String userId);

}

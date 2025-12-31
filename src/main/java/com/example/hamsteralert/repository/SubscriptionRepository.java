package com.example.hamsteralert.repository;

import com.example.hamsteralert.model.Subscription;
import com.example.hamsteralert.model.Ticker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findAllByUserId(Long userId);

    List<Subscription> findAllByUserIdAndTicker(Long userId, Ticker ticker);

    Subscription findByTimeframeAndTicker(Long timeframe, Ticker ticker);

    @Query(value = """
        select distinct ticker from subscription sub
        where sub.user_id = :userId
                """, nativeQuery = true)
    List<Ticker> findAllTickersByUserId(Long userId);

    Optional<Subscription> findByTickerAndTimeframeAndUserId(Ticker ticker, Long timeframe, Long userId);

    Boolean existsByTickerAndTimeframeAndUserId(Ticker ticker, Long timeframe, Long userId);
}

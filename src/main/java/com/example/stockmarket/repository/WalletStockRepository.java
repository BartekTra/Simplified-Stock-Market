package com.example.stockmarket.repository;

import com.example.stockmarket.model.WalletStock;
import com.example.stockmarket.model.WalletStockId;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WalletStockRepository extends JpaRepository<WalletStock, WalletStockId> {

    /**
     * Finds all stocks held by a specific wallet (no locking — read-only use).
     */
    List<WalletStock> findByWalletId(String walletId);

    /**
     * Finds a specific stock entry in a wallet without locking.
     */
    Optional<WalletStock> findByWalletIdAndStockName(String walletId, String stockName);

    /**
     * Acquires a pessimistic write lock on a wallet stock row.
     * Used during sell operations to prevent double-spend.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM WalletStock w WHERE w.walletId = :walletId AND w.stockName = :stockName")
    Optional<WalletStock> findByWalletIdAndStockNameWithLock(
            @Param("walletId") String walletId,
            @Param("stockName") String stockName);
}

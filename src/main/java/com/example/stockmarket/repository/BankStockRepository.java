package com.example.stockmarket.repository;

import com.example.stockmarket.model.BankStock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankStockRepository extends JpaRepository<BankStock, String> {

    /**
     * Acquires a pessimistic write lock on the row for the given stock name.
     * Used during buy/sell trade operations to prevent concurrent modifications.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BankStock b WHERE b.name = :name")
    Optional<BankStock> findByNameWithLock(@Param("name") String name);

    /**
     * Acquires pessimistic write locks on all bank stock rows.
     * Used during POST /stocks (bank reset) to prevent concurrent trades.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BankStock b")
    List<BankStock> findAllWithLock();
}

package com.example.stockmarket.service;

import com.example.stockmarket.exception.InsufficientStockException;
import com.example.stockmarket.exception.StockNotFoundException;
import com.example.stockmarket.model.AuditLogEntry;
import com.example.stockmarket.model.BankStock;
import com.example.stockmarket.model.WalletStock;
import com.example.stockmarket.repository.AuditLogRepository;
import com.example.stockmarket.repository.BankStockRepository;
import com.example.stockmarket.repository.WalletStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TradeService {

    private final BankStockRepository bankStockRepository;
    private final WalletStockRepository walletStockRepository;
    private final AuditLogRepository auditLogRepository;

    /**
     * Executes a buy or sell trade for exactly 1 unit of stock.
     * <p>
     * Concurrency guarantees:
     * - REPEATABLE_READ isolation prevents non-repeatable reads
     * - PESSIMISTIC_WRITE locks on BankStock serialise concurrent trades for the same stock
     * - PESSIMISTIC_WRITE locks on WalletStock during sell prevent double-spend
     * - Audit log is written in the same transaction, ensuring atomicity
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void executeTrade(String walletId, String stockName, String type) {
        switch (type) {
            case "buy" -> executeBuy(walletId, stockName);
            case "sell" -> executeSell(walletId, stockName);
            default -> throw new IllegalArgumentException("Invalid trade type: " + type + ". Must be 'buy' or 'sell'.");
        }
    }

    private void executeBuy(String walletId, String stockName) {
        // 1. Lock the bank stock row — serialise all operations on this stock
        BankStock bankStock = bankStockRepository.findByNameWithLock(stockName)
                .orElseThrow(() -> new StockNotFoundException(stockName));

        // 2. Check availability
        if (bankStock.getQuantity() <= 0) {
            throw new InsufficientStockException(
                    "Bank has 0 units of " + stockName + " available for purchase");
        }

        // 3. Decrement bank
        bankStock.setQuantity(bankStock.getQuantity() - 1);

        // 4. Find or create wallet stock entry, then increment
        WalletStock walletStock = walletStockRepository
                .findByWalletIdAndStockName(walletId, stockName)
                .orElse(new WalletStock(walletId, stockName, 0));
        walletStock.setQuantity(walletStock.getQuantity() + 1);
        walletStockRepository.save(walletStock);

        // 5. Audit log (same transaction)
        auditLogRepository.save(new AuditLogEntry("buy", walletId, stockName));

        log.debug("BUY: wallet={} stock={} bankQty={} walletQty={}",
                walletId, stockName, bankStock.getQuantity(), walletStock.getQuantity());
    }

    private void executeSell(String walletId, String stockName) {
        // 1. Lock the bank stock row first (consistent lock ordering: bank -> wallet)
        BankStock bankStock = bankStockRepository.findByNameWithLock(stockName)
                .orElseThrow(() -> new StockNotFoundException(stockName));

        // 2. Lock the wallet stock row to prevent double-spend
        WalletStock walletStock = walletStockRepository
                .findByWalletIdAndStockNameWithLock(walletId, stockName)
                .orElse(null);

        // 3. Check wallet has stock to sell
        if (walletStock == null || walletStock.getQuantity() <= 0) {
            throw new InsufficientStockException(
                    "Wallet " + walletId + " has 0 units of " + stockName + " to sell");
        }

        // 4. Transfer: wallet -1, bank +1
        walletStock.setQuantity(walletStock.getQuantity() - 1);
        bankStock.setQuantity(bankStock.getQuantity() + 1);

        // 5. Audit log (same transaction)
        auditLogRepository.save(new AuditLogEntry("sell", walletId, stockName));

        log.debug("SELL: wallet={} stock={} bankQty={} walletQty={}",
                walletId, stockName, bankStock.getQuantity(), walletStock.getQuantity());
    }
}

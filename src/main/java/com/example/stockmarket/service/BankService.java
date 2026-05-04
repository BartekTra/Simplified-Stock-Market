package com.example.stockmarket.service;

import com.example.stockmarket.dto.BankStocksResponse;
import com.example.stockmarket.dto.StockDto;
import com.example.stockmarket.model.BankStock;
import com.example.stockmarket.repository.BankStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BankService {

    private final BankStockRepository bankStockRepository;

    /**
     * Returns all bank stocks as a response DTO.
     */
    @Transactional(readOnly = true)
    public BankStocksResponse getAllStocks() {
        List<StockDto> stocks = bankStockRepository.findAll().stream()
                .map(bs -> new StockDto(bs.getName(), bs.getQuantity()))
                .toList();
        return new BankStocksResponse(stocks);
    }

    /**
     * Replaces the entire bank state with the provided stock values.
     * Stocks not in the request are zeroed out.
     * Uses pessimistic locking to prevent concurrent trades during reset.
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void replaceAllStocks(List<StockDto> stocks) {
        log.info("Replacing bank state with {} stock entries", stocks.size());

        // Lock and fetch all existing bank stocks
        List<BankStock> existing = bankStockRepository.findAllWithLock();
        Map<String, BankStock> existingMap = existing.stream()
                .collect(Collectors.toMap(BankStock::getName, Function.identity()));

        // Build a set of names from the incoming request
        Map<String, Long> requestedMap = stocks.stream()
                .collect(Collectors.toMap(StockDto::name, StockDto::quantity, (a, b) -> b));

        // Zero out stocks not in the request
        for (BankStock bs : existing) {
            if (!requestedMap.containsKey(bs.getName())) {
                bs.setQuantity(0);
            }
        }

        // Upsert each stock from the request
        for (var entry : requestedMap.entrySet()) {
            BankStock bs = existingMap.get(entry.getKey());
            if (bs != null) {
                bs.setQuantity(entry.getValue());
            } else {
                bankStockRepository.save(new BankStock(entry.getKey(), entry.getValue()));
            }
        }
    }
}

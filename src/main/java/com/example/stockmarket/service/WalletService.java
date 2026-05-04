package com.example.stockmarket.service;

import com.example.stockmarket.dto.StockDto;
import com.example.stockmarket.dto.WalletResponse;
import com.example.stockmarket.repository.WalletStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletStockRepository walletStockRepository;

    /**
     * Returns all stocks held by the given wallet.
     * Returns an empty stocks list if the wallet does not exist.
     */
    @Transactional(readOnly = true)
    public WalletResponse getWallet(String walletId) {
        List<StockDto> stocks = walletStockRepository.findByWalletId(walletId).stream()
                .map(ws -> new StockDto(ws.getStockName(), ws.getQuantity()))
                .toList();
        return new WalletResponse(walletId, stocks);
    }

    /**
     * Returns the quantity of a specific stock in a wallet.
     * Returns 0 if the wallet or stock entry does not exist.
     */
    @Transactional(readOnly = true)
    public long getStockQuantity(String walletId, String stockName) {
        return walletStockRepository.findByWalletIdAndStockName(walletId, stockName)
                .map(ws -> ws.getQuantity())
                .orElse(0L);
    }
}

package com.example.stockmarket.controller;

import com.example.stockmarket.dto.TradeRequest;
import com.example.stockmarket.dto.WalletResponse;
import com.example.stockmarket.service.TradeService;
import com.example.stockmarket.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;
    private final TradeService tradeService;

    @GetMapping("/{walletId}")
    public ResponseEntity<WalletResponse> getWallet(@PathVariable String walletId) {
        return ResponseEntity.ok(walletService.getWallet(walletId));
    }

    @GetMapping("/{walletId}/stocks/{stockName}")
    public ResponseEntity<Long> getStockQuantity(
            @PathVariable String walletId,
            @PathVariable String stockName) {
        return ResponseEntity.ok(walletService.getStockQuantity(walletId, stockName));
    }

    @PostMapping("/{walletId}/stocks/{stockName}")
    public ResponseEntity<Void> trade(
            @PathVariable String walletId,
            @PathVariable String stockName,
            @RequestBody TradeRequest request) {
        tradeService.executeTrade(walletId, stockName, request.type());
        return ResponseEntity.ok().build();
    }
}

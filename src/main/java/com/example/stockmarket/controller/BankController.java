package com.example.stockmarket.controller;

import com.example.stockmarket.dto.BankStocksRequest;
import com.example.stockmarket.dto.BankStocksResponse;
import com.example.stockmarket.service.BankService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stocks")
@RequiredArgsConstructor
public class BankController {

    private final BankService bankService;

    @GetMapping
    public ResponseEntity<BankStocksResponse> getAllStocks() {
        return ResponseEntity.ok(bankService.getAllStocks());
    }

    @PostMapping
    public ResponseEntity<Void> replaceStocks(@RequestBody BankStocksRequest request) {
        bankService.replaceAllStocks(request.stocks());
        return ResponseEntity.ok().build();
    }
}

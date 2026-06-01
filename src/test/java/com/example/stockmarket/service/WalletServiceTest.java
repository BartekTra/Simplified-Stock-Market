package com.example.stockmarket.service;

import com.example.stockmarket.dto.StockDto;
import com.example.stockmarket.dto.WalletResponse;
import com.example.stockmarket.model.WalletStock;
import com.example.stockmarket.repository.WalletStockRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletStockRepository walletStockRepository;

    @InjectMocks
    private WalletService walletService;

    // getWallet tests
    @Nested
    @DisplayName("getWallet")
    class GetWallet {

        @Test
        @DisplayName("should return wallet with mapped stocks when wallet has stocks")
        void should_return_wallet_with_stocks() {
            // GIVEN - repository returns 2 stocks
            List<WalletStock> dbStocks = List.of(
                    new WalletStock("wallet-1", "AAPL", 5),
                    new WalletStock("wallet-1", "GOOGL", 3)
            );
            when(walletStockRepository.findByWalletId("wallet-1"))
                    .thenReturn(dbStocks);

            // WHEN - call getWallet
            WalletResponse response = walletService.getWallet("wallet-1");

            // THEN - assert results
            assertEquals("wallet-1", response.id());
            assertEquals(2, response.stocks().size());
            assertEquals(new StockDto("AAPL", 5), response.stocks().get(0));
            assertEquals(new StockDto("GOOGL", 3), response.stocks().get(1));

            // verify repository called once
            verify(walletStockRepository).findByWalletId("wallet-1");
        }

        @Test
        @DisplayName("should return empty stocks list when wallet does not exist")
        void should_return_empty_stocks_for_nonexistent_wallet() {
            // GIVEN - repository return empty list for non-existent wallet
            when(walletStockRepository.findByWalletId("unknown"))
                    .thenReturn(Collections.emptyList());

            // WHEN - call getWallet
            WalletResponse response = walletService.getWallet("unknown");

            // THEN - assert results
            assertEquals("unknown", response.id());
            assertTrue(response.stocks().isEmpty());
        }

        @Test
        @DisplayName("should correctly map entity fields to DTO")
        void should_map_entity_to_dto_correctly() {
            // GIVEN - This test checks field mapping
            // WalletStock has fields walletId, stockName, quantity
            // StockDto has fields name, quantity
            // We want to make sure stockName == name
            WalletStock entity = new WalletStock("w1", "TSLA", 42);
            when(walletStockRepository.findByWalletId("w1"))
                    .thenReturn(List.of(entity));

            // WHEN
            WalletResponse response = walletService.getWallet("w1");

            // THEN
            StockDto dto = response.stocks().get(0);
            assertEquals("TSLA", dto.name());     // stockName == name
            assertEquals(42, dto.quantity());       // quantity == quantity
        }
    }

    // getStockQuantity tests

    @Nested
    @DisplayName("getStockQuantity")
    class GetStockQuantity {

        @Test
        @DisplayName("should return quantity when stock exists in wallet")
        void should_return_quantity_when_stock_exists() {
            // GIVEN - repository returns stock
            WalletStock stock = new WalletStock("wallet-1", "AAPL", 10);
            when(walletStockRepository.findByWalletIdAndStockName("wallet-1", "AAPL"))
                    .thenReturn(Optional.of(stock));

            // WHEN - call getStockQuantity
            long quantity = walletService.getStockQuantity("wallet-1", "AAPL");

            // THEN - assert results
            assertEquals(10, quantity);
        }

        @Test
        @DisplayName("should return 0 when stock does not exist in wallet")
        void should_return_zero_when_stock_not_found() {
            // GIVEN - repository returns empty optional
            when(walletStockRepository.findByWalletIdAndStockName("wallet-1", "MSFT"))
                    .thenReturn(Optional.empty());

            // WHEN - call getStockQuantity
            long quantity = walletService.getStockQuantity("wallet-1", "MSFT");

            // THEN - returns 0 instead of throwing exception
            assertEquals(0, quantity);
        }

        @Test
        @DisplayName("should return 0 when wallet does not exist")
        void should_return_zero_for_nonexistent_wallet() {
            // GIVEN - nonexistent wallet, repository returns empty
            when(walletStockRepository.findByWalletIdAndStockName("phantom", "AAPL"))
                    .thenReturn(Optional.empty());

            // WHEN - call getStockQuantity
            long quantity = walletService.getStockQuantity("phantom", "AAPL");

            // THEN - returns 0
            assertEquals(0, quantity);
        }
    }
}

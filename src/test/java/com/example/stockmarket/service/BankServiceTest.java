package com.example.stockmarket.service;

import com.example.stockmarket.dto.BankStocksResponse;
import com.example.stockmarket.dto.StockDto;
import com.example.stockmarket.model.BankStock;
import com.example.stockmarket.repository.BankStockRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BankServiceTest {

    @Mock
    private BankStockRepository bankStockRepository;

    @InjectMocks
    private BankService bankService;

    // getAllStocks tests
    @Nested
    @DisplayName("getAllStocks")
    class GetAllStocks {

        @Test
        @DisplayName("should return all stocks mapped to DTOs when bank has stocks")
        void should_return_all_stocks() {
            // GIVEN - repository returns 2 bank stocks
            List<BankStock> dbStocks = List.of(
                    new BankStock("AAPL", 100),
                    new BankStock("GOOGL", 50)
            );
            when(bankStockRepository.findAll()).thenReturn(dbStocks);

            // WHEN - call getAllStocks
            BankStocksResponse response = bankService.getAllStocks();

            // THEN - assert results
            assertEquals(2, response.stocks().size());
            assertEquals(new StockDto("AAPL", 100), response.stocks().get(0));
            assertEquals(new StockDto("GOOGL", 50), response.stocks().get(1));

            // verify repository called once
            verify(bankStockRepository).findAll();
        }

        @Test
        @DisplayName("should return empty stocks list when bank has no stocks")
        void should_return_empty_stocks_when_bank_is_empty() {
            // GIVEN - repository returns empty list
            when(bankStockRepository.findAll()).thenReturn(Collections.emptyList());

            // WHEN - call getAllStocks
            BankStocksResponse response = bankService.getAllStocks();

            // THEN - assert results
            assertTrue(response.stocks().isEmpty());
        }

        @Test
        @DisplayName("should correctly map entity fields to DTO")
        void should_map_entity_to_dto_correctly() {
            // GIVEN - BankStock has fields name, quantity
            // StockDto has fields name, quantity
            BankStock entity = new BankStock("TSLA", 42);
            when(bankStockRepository.findAll()).thenReturn(List.of(entity));

            // WHEN
            BankStocksResponse response = bankService.getAllStocks();

            // THEN
            StockDto dto = response.stocks().get(0);
            assertEquals("TSLA", dto.name());
            assertEquals(42, dto.quantity());
        }
    }

    // replaceAllStocks tests
    @Nested
    @DisplayName("replaceAllStocks")
    class ReplaceAllStocks {

        @Test
        @DisplayName("should update existing stock quantities from request")
        void should_update_existing_stocks() {
            // GIVEN - bank has AAPL with 100, request sets AAPL to 200
            BankStock existingAapl = new BankStock("AAPL", 100);
            when(bankStockRepository.findAllWithLock()).thenReturn(List.of(existingAapl));

            List<StockDto> request = List.of(new StockDto("AAPL", 200));

            // WHEN - call replaceAllStocks
            bankService.replaceAllStocks(request);

            // THEN - existing stock quantity updated
            assertEquals(200, existingAapl.getQuantity());

            // verify no new save calls (update via dirty checking)
            verify(bankStockRepository, never()).save(any());
        }

        @Test
        @DisplayName("should zero out stocks not present in request")
        void should_zero_out_stocks_not_in_request() {
            // GIVEN - bank has AAPL and GOOGL, request only has AAPL
            BankStock existingAapl = new BankStock("AAPL", 100);
            BankStock existingGoogl = new BankStock("GOOGL", 50);
            when(bankStockRepository.findAllWithLock())
                    .thenReturn(List.of(existingAapl, existingGoogl));

            List<StockDto> request = List.of(new StockDto("AAPL", 100));

            // WHEN - call replaceAllStocks
            bankService.replaceAllStocks(request);

            // THEN - GOOGL quantity zeroed out
            assertEquals(100, existingAapl.getQuantity());
            assertEquals(0, existingGoogl.getQuantity());
        }

        @Test
        @DisplayName("should save new stock when it does not exist in bank")
        void should_save_new_stock() {
            // GIVEN - bank is empty, request has a new stock
            when(bankStockRepository.findAllWithLock()).thenReturn(Collections.emptyList());

            List<StockDto> request = List.of(new StockDto("MSFT", 75));

            // WHEN - call replaceAllStocks
            bankService.replaceAllStocks(request);

            // THEN - new stock saved via repository
            verify(bankStockRepository).save(argThat(bs ->
                    "MSFT".equals(bs.getName()) && bs.getQuantity() == 75
            ));
        }

        @Test
        @DisplayName("should handle mixed update, zero-out, and create in single call")
        void should_handle_mixed_operations() {
            // GIVEN - bank has AAPL(100) and GOOGL(50)
            // request has AAPL(200) and MSFT(30)
            // expected: AAPL updated to 200, GOOGL zeroed out, MSFT created
            BankStock existingAapl = new BankStock("AAPL", 100);
            BankStock existingGoogl = new BankStock("GOOGL", 50);
            when(bankStockRepository.findAllWithLock())
                    .thenReturn(List.of(existingAapl, existingGoogl));

            List<StockDto> request = List.of(
                    new StockDto("AAPL", 200),
                    new StockDto("MSFT", 30)
            );

            // WHEN - call replaceAllStocks
            bankService.replaceAllStocks(request);

            // THEN - verify all three operations
            assertEquals(200, existingAapl.getQuantity());  // updated
            assertEquals(0, existingGoogl.getQuantity());    // zeroed out
            verify(bankStockRepository).save(argThat(bs ->   // new stock created
                    "MSFT".equals(bs.getName()) && bs.getQuantity() == 30
            ));
        }

        @Test
        @DisplayName("should handle empty request by zeroing out all existing stocks")
        void should_zero_out_all_when_request_is_empty() {
            // GIVEN - bank has stocks, request is empty
            BankStock existingAapl = new BankStock("AAPL", 100);
            BankStock existingGoogl = new BankStock("GOOGL", 50);
            when(bankStockRepository.findAllWithLock())
                    .thenReturn(List.of(existingAapl, existingGoogl));

            List<StockDto> request = Collections.emptyList();

            // WHEN - call replaceAllStocks
            bankService.replaceAllStocks(request);

            // THEN - all stocks zeroed out
            assertEquals(0, existingAapl.getQuantity());
            assertEquals(0, existingGoogl.getQuantity());

            // no new saves
            verify(bankStockRepository, never()).save(any());
        }

        @Test
        @DisplayName("should use last value when request has duplicate stock names")
        void should_use_last_value_for_duplicate_names() {
            // GIVEN - bank is empty, request has duplicate AAPL entries
            when(bankStockRepository.findAllWithLock()).thenReturn(Collections.emptyList());

            List<StockDto> request = List.of(
                    new StockDto("AAPL", 100),
                    new StockDto("AAPL", 999)
            );

            // WHEN - call replaceAllStocks
            bankService.replaceAllStocks(request);

            // THEN - the last value (999) wins due to merge function (a, b) -> b
            verify(bankStockRepository).save(argThat(bs ->
                    "AAPL".equals(bs.getName()) && bs.getQuantity() == 999
            ));
        }
    }
}

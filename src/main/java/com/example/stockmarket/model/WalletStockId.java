package com.example.stockmarket.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Composite primary key for {@link WalletStock}.
 */
public class WalletStockId implements Serializable {

    private String walletId;
    private String stockName;

    public WalletStockId() {
    }

    public WalletStockId(String walletId, String stockName) {
        this.walletId = walletId;
        this.stockName = stockName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WalletStockId that = (WalletStockId) o;
        return Objects.equals(walletId, that.walletId) &&
                Objects.equals(stockName, that.stockName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(walletId, stockName);
    }
}

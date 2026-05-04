package com.example.stockmarket.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wallet_stocks")
@IdClass(WalletStockId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WalletStock {

    @Id
    @Column(name = "wallet_id", nullable = false)
    private String walletId;

    @Id
    @Column(name = "stock_name", nullable = false)
    private String stockName;

    @Column(name = "quantity", nullable = false)
    private long quantity;
}

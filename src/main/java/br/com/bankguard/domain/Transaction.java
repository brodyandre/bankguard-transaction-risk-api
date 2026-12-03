package br.com.bankguard.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record Transaction(Channel channel, BigDecimal amount, boolean activeAccount, boolean newDevice) {
    public Transaction {
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(amount, "amount");
        // Evita arredondamento implícito de valores monetários.
        if (amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2 || amount.compareTo(new BigDecimal("9999999999.99")) > 0) {
            throw new IllegalArgumentException("Valor monetário inválido");
        }
    }
}

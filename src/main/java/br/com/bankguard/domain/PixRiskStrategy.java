package br.com.bankguard.domain;

import java.math.BigDecimal;
import java.util.ArrayList;

public final class PixRiskStrategy implements RiskStrategy {
    public Channel channel() { return Channel.PIX; }

    public Score score(Transaction transaction) {
        int points = 0;
        var reasons = new ArrayList<String>();
        if (transaction.amount().compareTo(new BigDecimal("2000.00")) >= 0) {
            points += 40;
            reasons.add("HIGH_TRANSACTION_AMOUNT");
        }
        if (transaction.newDevice()) {
            points += 30;
            reasons.add("NEW_DEVICE");
        }
        return new Score(points, reasons);
    }
}

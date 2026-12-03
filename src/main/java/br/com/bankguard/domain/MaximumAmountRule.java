package br.com.bankguard.domain;

import java.util.Optional;

public final class MaximumAmountRule implements ValidationRule {
    public Optional<String> rejection(Transaction transaction) {
        return transaction.amount().compareTo(RiskPolicy.INSTANCE.limit()) > 0
                ? Optional.of("DEMO_LIMIT_EXCEEDED") : Optional.empty();
    }
}

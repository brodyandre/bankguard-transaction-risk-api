package br.com.bankguard.domain;

import java.util.Optional;

public final class ActiveAccountRule implements ValidationRule {
    public Optional<String> rejection(Transaction transaction) {
        return transaction.activeAccount() ? Optional.empty() : Optional.of("INACTIVE_ACCOUNT");
    }
}

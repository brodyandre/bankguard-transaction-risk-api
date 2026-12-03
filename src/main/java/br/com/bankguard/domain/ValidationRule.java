package br.com.bankguard.domain;

import java.util.Optional;

@FunctionalInterface
public interface ValidationRule {
    Optional<String> rejection(Transaction transaction);
}

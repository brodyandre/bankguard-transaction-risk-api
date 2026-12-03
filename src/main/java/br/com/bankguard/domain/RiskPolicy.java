package br.com.bankguard.domain;

import java.math.BigDecimal;

// Singleton imutável: todas as estratégias consultam a mesma política demonstrativa.
public enum RiskPolicy {
    INSTANCE;

    public String version() { return "1.0.0"; }
    public BigDecimal limit() { return new BigDecimal("10000.00"); }
    public int reviewScore() { return 50; }
}

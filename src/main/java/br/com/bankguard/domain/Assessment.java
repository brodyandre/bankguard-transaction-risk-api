package br.com.bankguard.domain;

import java.util.List;

public record Assessment(Decision decision, Integer riskScore, List<String> reasons, String policyVersion) {
    public Assessment {
        reasons = List.copyOf(reasons);
    }
}

package br.com.bankguard.api;

import br.com.bankguard.domain.*;
import br.com.bankguard.persistence.AnalysisEntity;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AnalysisResponse(UUID id, Channel channel, BigDecimal amount, boolean activeAccount,
                               boolean newDevice, Decision decision, Integer riskScore, List<String> reasons,
                               String policyVersion, Instant analyzedAt) {
    public static AnalysisResponse from(AnalysisEntity a) {
        return new AnalysisResponse(a.getId(), a.getChannel(), a.getAmount(), a.isActiveAccount(),
                a.isNewDevice(), a.getDecision(), a.getRiskScore(), a.getReasons(), a.getPolicyVersion(), a.getAnalyzedAt());
    }
}

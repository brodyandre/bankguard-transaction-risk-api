package br.com.bankguard.domain;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class RiskAnalysisFacade {
    private final List<ValidationRule> rules;
    private final Map<Channel, RiskStrategy> strategies;

    public RiskAnalysisFacade(List<ValidationRule> rules, List<RiskStrategy> strategies) {
        this.rules = List.copyOf(rules);
        var registry = new EnumMap<Channel, RiskStrategy>(Channel.class);
        for (var strategy : strategies) {
            if (registry.putIfAbsent(strategy.channel(), strategy) != null)
                throw new IllegalArgumentException("Estratégia duplicada");
        }
        if (registry.size() != Channel.values().length)
            throw new IllegalArgumentException("Estratégia ausente");
        this.strategies = Map.copyOf(registry);
    }

    public Assessment analyze(Transaction transaction) {
        // A cadeia para na primeira regra impeditiva. Não existe escore para uma análise bloqueada.
        for (var rule : rules) {
            var reason = rule.rejection(transaction);
            if (reason.isPresent())
                return new Assessment(Decision.REJECTED, null, List.of(reason.get()), RiskPolicy.INSTANCE.version());
        }
        var score = strategies.get(transaction.channel()).score(transaction);
        var decision = score.points() >= RiskPolicy.INSTANCE.reviewScore() ? Decision.REVIEW : Decision.APPROVED;
        var reasons = score.reasons().isEmpty() ? List.of("DEMO_RULES_PASSED") : score.reasons();
        return new Assessment(decision, score.points(), reasons, RiskPolicy.INSTANCE.version());
    }
}

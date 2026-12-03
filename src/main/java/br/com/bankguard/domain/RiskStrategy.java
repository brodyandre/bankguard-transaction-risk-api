package br.com.bankguard.domain;

import java.util.List;

public interface RiskStrategy {
    Channel channel();
    Score score(Transaction transaction);

    record Score(int points, List<String> reasons) {
        public Score { reasons = List.copyOf(reasons); }
    }
}

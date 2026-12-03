package br.com.bankguard.application;

import br.com.bankguard.domain.*;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RiskConfiguration {
    @Bean
    RiskAnalysisFacade riskAnalysisFacade() {
        return new RiskAnalysisFacade(List.of(new ActiveAccountRule(), new MaximumAmountRule()),
                List.of(new PixRiskStrategy(), new CardRiskStrategy()));
    }
}

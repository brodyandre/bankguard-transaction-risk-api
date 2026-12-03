package br.com.bankguard;

import br.com.bankguard.domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RiskAnalysisTest {
    private final RiskAnalysisFacade facade = new RiskAnalysisFacade(
            List.of(new ActiveAccountRule(), new MaximumAmountRule()),
            List.of(new PixRiskStrategy(), new CardRiskStrategy()));

    @ParameterizedTest
    @CsvSource({
        "PIX,150,true,false,APPROVED,0",
        "PIX,1999.99,true,true,APPROVED,30",
        "PIX,2000,true,true,REVIEW,70",
        "CARD,999.99,true,true,APPROVED,20",
        "CARD,1000,true,false,REVIEW,50",
        "PIX,10000,true,false,APPROVED,40"
    })
    void scores(Channel channel, String amount, boolean active, boolean device, Decision decision, int score) {
        var result = facade.analyze(new Transaction(channel, new BigDecimal(amount), active, device));
        assertEquals(decision, result.decision());
        assertEquals(score, result.riskScore());
    }

    @Test
    void firstBlockingRuleWins() {
        var result = facade.analyze(new Transaction(Channel.PIX, new BigDecimal("10000.01"), false, true));
        assertEquals(Decision.REJECTED, result.decision());
        assertNull(result.riskScore());
        assertEquals(List.of("INACTIVE_ACCOUNT"), result.reasons());
    }

    @Test
    void blocksAboveLimit() {
        var result = facade.analyze(new Transaction(Channel.CARD, new BigDecimal("10000.01"), true, false));
        assertEquals(Decision.REJECTED, result.decision());
        assertEquals(List.of("DEMO_LIMIT_EXCEEDED"), result.reasons());
    }

    @Test
    void rejectsInvalidMoney() {
        assertThrows(IllegalArgumentException.class, () -> new Transaction(Channel.PIX, BigDecimal.ZERO, true, false));
        assertThrows(IllegalArgumentException.class, () -> new Transaction(Channel.PIX, new BigDecimal("1.001"), true, false));
    }

    @Test
    void detectsDuplicateStrategy() {
        assertThrows(IllegalArgumentException.class, () -> new RiskAnalysisFacade(List.of(),
                List.of(new PixRiskStrategy(), new PixRiskStrategy())));
    }
}

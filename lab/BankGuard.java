import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class BankGuard {
    enum Channel { PIX, CARD }
    enum Decision { APPROVED, REVIEW, REJECTED }

    record Transaction(Channel channel, BigDecimal amount, boolean activeAccount,
                       boolean newDevice) {
        Transaction {
            // BigDecimal preserva a representacao decimal dos valores monetarios.
            Objects.requireNonNull(channel, "channel");
            Objects.requireNonNull(amount, "amount");
            if (amount.signum() <= 0) {
                throw new IllegalArgumentException("Amount must be positive");
            }
        }
    }

    record Result(Decision decision, int score, String reason) {}

    // Singleton: uma politica imutavel evita que as estrategias usem limites diferentes.
    enum RiskPolicy {
        INSTANCE;
        final BigDecimal pixThreshold = new BigDecimal("2000.00");
        final BigDecimal cardThreshold = new BigDecimal("1000.00");
        final int reviewThreshold = 50;
    }

    // Strategy: Pix e cartao podem evoluir com regras de pontuacao independentes.
    interface RiskStrategy {
        int score(Transaction transaction);
    }

    static final class PixStrategy implements RiskStrategy {
        public int score(Transaction t) {
            return (t.amount().compareTo(RiskPolicy.INSTANCE.pixThreshold) >= 0 ? 40 : 0)
                   + (t.newDevice() ? 30 : 0);
        }
    }

    static final class CardStrategy implements RiskStrategy {
        public int score(Transaction t) {
            return (t.amount().compareTo(RiskPolicy.INSTANCE.cardThreshold) >= 0 ? 50 : 0)
                   + (t.newDevice() ? 20 : 0);
        }
    }

    // Chain of Responsibility: uma regra impeditiva encerra a analise antes da pontuacao.
    interface Validation {
        String rejection(Transaction t);
    }

    static final class ActiveAccountValidation implements Validation {
        public String rejection(Transaction t) {
            return t.activeAccount() ? null : "INACTIVE_ACCOUNT";
        }
    }

    static final class MaximumAmountValidation implements Validation {
        public String rejection(Transaction t) {
            return t.amount().compareTo(new BigDecimal("10000.00")) > 0
                    ? "DEMO_LIMIT_EXCEEDED" : null;
        }
    }

    // Facade: o cliente nao precisa conhecer a ordem das validacoes e estrategias.
    static final class RiskFacade {
        private final List<Validation> validations = List.of(
                new ActiveAccountValidation(), new MaximumAmountValidation());

        Result analyze(Transaction t) {
            Objects.requireNonNull(t, "transaction");
            for (Validation validation : validations) {
                String reason = validation.rejection(t);
                if (reason != null) return new Result(Decision.REJECTED, 0, reason);
            }
            RiskStrategy strategy = switch (t.channel()) {
                case PIX -> new PixStrategy();
                case CARD -> new CardStrategy();
            };
            int score = strategy.score(t);
            if (score >= RiskPolicy.INSTANCE.reviewThreshold)
                return new Result(Decision.REVIEW, score, "DEMO_RISK_THRESHOLD");
            return new Result(Decision.APPROVED, score, "DEMO_RULES_PASSED");
        }
    }

    static Transaction transaction(Channel channel, String amount,
                                   boolean activeAccount, boolean newDevice) {
        return new Transaction(channel, new BigDecimal(amount), activeAccount, newDevice);
    }

    static void check(Result actual, Decision decision, int score, String reason) {
        Result expected = new Result(decision, score, reason);
        if (!expected.equals(actual))
            throw new AssertionError("Expected " + expected + "; got " + actual);
        System.out.println("PASS " + actual);
    }

    public static void main(String[] args) {
        RiskFacade facade = new RiskFacade();
        check(facade.analyze(transaction(Channel.PIX, "150.00", true, false)),
                Decision.APPROVED, 0, "DEMO_RULES_PASSED");
        check(facade.analyze(transaction(Channel.PIX, "2000.00", true, true)),
                Decision.REVIEW, 70, "DEMO_RISK_THRESHOLD");
        check(facade.analyze(transaction(Channel.CARD, "1000.00", true, false)),
                Decision.REVIEW, 50, "DEMO_RISK_THRESHOLD");
        check(facade.analyze(transaction(Channel.PIX, "150.00", false, true)),
                Decision.REJECTED, 0, "INACTIVE_ACCOUNT");
        check(facade.analyze(transaction(Channel.CARD, "10000.01", true, false)),
                Decision.REJECTED, 0, "DEMO_LIMIT_EXCEEDED");
        check(facade.analyze(transaction(Channel.PIX, "10000.00", true, false)),
                Decision.APPROVED, 40, "DEMO_RULES_PASSED");
        try {
            transaction(Channel.PIX, "0.00", true, false);
            throw new AssertionError("Zero accepted");
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS invalid amount rejected");
        }
        System.out.println("7/7 checks passed");
    }
}

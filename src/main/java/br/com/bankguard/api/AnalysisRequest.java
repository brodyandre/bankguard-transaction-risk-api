package br.com.bankguard.api;

import br.com.bankguard.domain.Channel;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AnalysisRequest(
        @NotNull Channel channel,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @NotNull Boolean activeAccount,
        @NotNull Boolean newDevice) {}

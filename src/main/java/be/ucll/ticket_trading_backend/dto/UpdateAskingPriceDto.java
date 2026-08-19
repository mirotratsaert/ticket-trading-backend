package be.ucll.ticket_trading_backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record UpdateAskingPriceDto(
        @NotNull @Positive BigDecimal askingPrice) {
}
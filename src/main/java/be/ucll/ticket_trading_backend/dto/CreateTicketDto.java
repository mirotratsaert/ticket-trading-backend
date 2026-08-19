package be.ucll.ticket_trading_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record CreateTicketDto(
        @NotBlank String code,
        @NotNull @Positive BigDecimal askingPrice) {
}
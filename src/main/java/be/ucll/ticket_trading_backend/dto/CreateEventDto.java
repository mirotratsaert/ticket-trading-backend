package be.ucll.ticket_trading_backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateEventDto(
        @NotBlank String name,
        @Size(max = 2000) String description,
        @NotNull Long venueId,
        @NotNull @Positive BigDecimal originalPrice,
        @NotNull @FutureOrPresent LocalDate eventDate) {
}
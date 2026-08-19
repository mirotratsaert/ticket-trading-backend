package be.ucll.ticket_trading_backend.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateVerificationDto(@NotNull Boolean verified) {
}
package be.ucll.ticket_trading_backend.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateVenueDto(
        @NotBlank String name,
        @NotBlank String street,
        @NotBlank String houseNumber,
        @NotBlank String postalCode,
        @NotBlank String city) {
}
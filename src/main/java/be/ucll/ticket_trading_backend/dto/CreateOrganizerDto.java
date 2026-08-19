package be.ucll.ticket_trading_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record CreateOrganizerDto(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank String password,
        @URL String verificationUrl
) {
}
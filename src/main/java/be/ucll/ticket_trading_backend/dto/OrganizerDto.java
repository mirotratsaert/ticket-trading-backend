package be.ucll.ticket_trading_backend.dto;

public record OrganizerDto(
        Long id,
        String name,
        String email,
        String verificationUrl
) {
}
package be.ucll.ticket_trading_backend.dto;

public record VenueDto(Long id, String name, String street, String houseNumber,
                       String postalCode, String city) {
}
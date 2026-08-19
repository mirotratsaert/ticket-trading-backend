package be.ucll.ticket_trading_backend.dto;

import java.util.Map;

public record ErrorResponseDto(int status, String message, Map<String, String> fieldErrors) {

    public ErrorResponseDto(int status, String message) {
        this(status, message, null);
    }
}
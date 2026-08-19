package be.ucll.ticket_trading_backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import java.time.Duration;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secretKey, @DefaultValue Token token) {
    public record Token(@DefaultValue("ticket-trading-backend") String issuer,
                        @DefaultValue("30m") Duration lifetime) {
    }
}
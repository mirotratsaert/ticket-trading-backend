package be.ucll.ticket_trading_backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "admin")
public record AdminProperties(@DefaultValue("admin@tickettradingbackend.local") String email) {
}
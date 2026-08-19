package be.ucll.ticket_trading_backend.security;

import be.ucll.ticket_trading_backend.config.JwtProperties;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import java.time.Instant;

@Service
public class TokenService {
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    public TokenService(JwtEncoder jwtEncoder, JwtProperties jwtProperties) {
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
    }
//token aanmaken
    public String generateToken(Long id, String email, String role) {
        final var now = Instant.now();
        final var expiresAt = now.plus(jwtProperties.token().lifetime());

        final var header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        final var claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.token().issuer())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(String.valueOf(id))
                .claim("email", email)
                .claim("role", role)
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
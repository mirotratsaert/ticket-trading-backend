package be.ucll.ticket_trading_backend.config;

import be.ucll.ticket_trading_backend.model.Admin;
import be.ucll.ticket_trading_backend.repository.AdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.security.SecureRandom;
import java.util.Base64;

@Configuration
@EnableConfigurationProperties(AdminProperties.class)
public class AdminInitializerConfig {
    private static final Logger logger = LoggerFactory.getLogger(AdminInitializerConfig.class);
//admin aanmaken als er nog geen bestaat
    @Bean
    public ApplicationRunner createDefaultAdmin(AdminRepository adminRepository,
                                                PasswordEncoder passwordEncoder,
                                                AdminProperties adminProperties) {
        return args -> {
            if (adminRepository.count() > 0) {
                return;
            }

            final var randomBytes = new byte[16];
            new SecureRandom().nextBytes(randomBytes);
            final var generatedPassword = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

            final var admin = new Admin(adminProperties.email(), passwordEncoder.encode(generatedPassword));
            adminRepository.save(admin);

            logger.warn("No admin account found. Created one with email '{}' and generated password '{}'. " +
                    "Use these credentials to log in.", adminProperties.email(), generatedPassword);
        };
    }
}
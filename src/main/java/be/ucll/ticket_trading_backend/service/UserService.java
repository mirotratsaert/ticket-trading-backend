package be.ucll.ticket_trading_backend.service;

import be.ucll.ticket_trading_backend.dto.CreateUserDto;
import be.ucll.ticket_trading_backend.dto.UserDto;
import be.ucll.ticket_trading_backend.model.User;
import be.ucll.ticket_trading_backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
//user met unieke email en gehashed passwoord aanmaken
    public UserDto register(CreateUserDto dto) {
        final var email = dto.email().toLowerCase(Locale.ROOT);

        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalStateException("Email already in use: " + email);
        }

        final var hashedPassword = passwordEncoder.encode(dto.password());
        final var user = new User(dto.name(), email, hashedPassword);
        return toDto(userRepository.save(user));
    }

    private UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getName(), user.getEmail());
    }
}
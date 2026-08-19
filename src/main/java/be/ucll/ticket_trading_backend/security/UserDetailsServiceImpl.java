package be.ucll.ticket_trading_backend.security;

import be.ucll.ticket_trading_backend.repository.AdminRepository;
import be.ucll.ticket_trading_backend.repository.OrganizerRepository;
import be.ucll.ticket_trading_backend.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final AdminRepository adminRepository;
    private final OrganizerRepository organizerRepository;
    private final UserRepository userRepository;

    public UserDetailsServiceImpl(AdminRepository adminRepository, OrganizerRepository organizerRepository,
                                  UserRepository userRepository) {
        this.adminRepository = adminRepository;
        this.organizerRepository = organizerRepository;
        this.userRepository = userRepository;
    }
    //nagaan of de user in 1 van de tabellen zit, kijkt eerst naar admin dan organizer en dan naar user
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        final var email = username.toLowerCase(Locale.ROOT);

        final var admin = adminRepository.findByEmail(email);
        if (admin.isPresent()) {
            return new AdminDetails(admin.get());
        }

        final var organizer = organizerRepository.findByEmail(email);
        if (organizer.isPresent()) {
            return new OrganizerDetails(organizer.get());
        }

        final var user = userRepository.findByEmail(email);
        if (user.isPresent()) {
            return new MemberDetails(user.get());
        }

        throw new UsernameNotFoundException(username);
    }
}
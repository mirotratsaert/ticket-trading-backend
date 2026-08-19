package be.ucll.ticket_trading_backend.security;

import be.ucll.ticket_trading_backend.model.Organizer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

public record OrganizerDetails(Organizer organizer) implements UserDetails {
    public Long id() { return organizer.getId(); }

    @Override
    public String getUsername() { return organizer.getEmail(); }

    @Override
    public String getPassword() { return organizer.getHashedPassword(); }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_ORGANIZER"));
    }
}
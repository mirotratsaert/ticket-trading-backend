package be.ucll.ticket_trading_backend.security;

import be.ucll.ticket_trading_backend.model.Admin;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

public record AdminDetails(Admin admin) implements UserDetails {
    public Long id() { return admin.getId(); }

    @Override
    public String getUsername() { return admin.getEmail(); }

    @Override
    public String getPassword() { return admin.getHashedPassword(); }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }
}
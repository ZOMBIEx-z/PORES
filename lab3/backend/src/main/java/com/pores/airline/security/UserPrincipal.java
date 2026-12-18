package com.pores.airline.security;

import com.pores.airline.domain.UserAccount;
import com.pores.airline.view.UserView;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String email;
    private final String fullName;
    private final String passwordHash;
    private final boolean enabled;
    private final LocalDateTime createdAt;
    private final List<String> roles;
    private final List<SimpleGrantedAuthority> authorities;

    public UserPrincipal(UserAccount account) {
        this.id = account.getId();
        this.username = account.getUsername();
        this.email = account.getEmail();
        this.fullName = account.getFullName();
        this.passwordHash = account.getPasswordHash();
        this.enabled = account.isEnabled();
        this.createdAt = account.getCreatedAt();
        this.roles = List.copyOf(account.getRoles());
        this.authorities = this.roles.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return fullName;
    }

    public List<String> getRoles() {
        return roles;
    }

    public boolean isAdmin() {
        return roles.contains("ROLE_ADMIN");
    }

    public UserView toUserView() {
        return new UserView(id, username, email, fullName, roles, createdAt);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}

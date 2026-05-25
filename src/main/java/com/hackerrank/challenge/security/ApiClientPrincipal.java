package com.hackerrank.challenge.security;

import com.hackerrank.challenge.model.enums.ApiScope;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Getter
public class ApiClientPrincipal implements UserDetails {

    private final Long sellerId;
    private final String clientKey;
    private final List<ApiScope> scopes;

    public ApiClientPrincipal(Long sellerId, String clientKey, List<ApiScope> scopes) {
        this.sellerId = sellerId;
        this.clientKey = clientKey;
        this.scopes = List.copyOf(scopes);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_API_CLIENT"));
        for (ApiScope scope : scopes) {
            authorities.add(new SimpleGrantedAuthority("SCOPE_" + scope.name()));
        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return clientKey;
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
        return true;
    }
}

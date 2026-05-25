package com.hackerrank.challenge.security;

import com.hackerrank.challenge.model.SellerAccount;
import com.hackerrank.challenge.repository.SellerAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SellerUserDetailsService implements UserDetailsService {

    private final SellerAccountRepository sellerAccountRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        SellerAccount account = sellerAccountRepository.findByUsernameAndActiveTrue(username)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
        return new SellerPrincipal(account.getSellerId(), account.getUsername());
    }

    public SellerAccount loadAccount(String username) {
        return sellerAccountRepository.findByUsernameAndActiveTrue(username)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
    }
}

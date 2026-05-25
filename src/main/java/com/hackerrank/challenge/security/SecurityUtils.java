package com.hackerrank.challenge.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long currentSellerId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new IllegalStateException("Not authenticated");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof SellerPrincipal seller) {
            return seller.getSellerId();
        }
        if (principal instanceof ApiClientPrincipal client) {
            return client.getSellerId();
        }
        throw new IllegalStateException("Seller not authenticated");
    }

    public static boolean isSellerToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof SellerPrincipal;
    }
}

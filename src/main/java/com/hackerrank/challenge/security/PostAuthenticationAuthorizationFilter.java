package com.hackerrank.challenge.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Regras pós-autenticação JWT: escopo de API client e endpoints só para token de seller.
 */
@Component
@RequiredArgsConstructor
public class PostAuthenticationAuthorizationFilter extends OncePerRequestFilter {

    private static final Pattern BUYER_MESSAGES = Pattern.compile(".*/questions/\\d+/buyer-messages$");
    private static final Pattern ORDER_QUESTIONS = Pattern.compile(".*/orders/\\d+/questions$");

    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            filterChain.doFilter(request, response);
            return;
        }

        if (auth.getPrincipal() instanceof ApiClientPrincipal) {
            if (!isAllowedApiClientRoute(request)) {
                SecurityResponses.writeForbidden(
                        objectMapper, response, "API client token is not allowed for this endpoint");
                return;
            }
        }

        if (request.getRequestURI().startsWith("/api/v1/security/")
                && !SecurityUtils.isSellerToken()) {
            SecurityResponses.writeForbidden(
                    objectMapper, response, "Seller admin token required for security endpoints");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isAllowedApiClientRoute(HttpServletRequest request) {
        String path = request.getRequestURI();
        String method = request.getMethod();
        if (HttpMethod.POST.matches(method) && BUYER_MESSAGES.matcher(path).matches()) {
            return true;
        }
        return HttpMethod.GET.matches(method) && ORDER_QUESTIONS.matcher(path).matches();
    }
}

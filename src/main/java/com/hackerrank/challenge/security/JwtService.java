package com.hackerrank.challenge.security;

import com.hackerrank.challenge.model.enums.ApiScope;
import com.hackerrank.challenge.model.enums.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JwtService {

    private static final String CLAIM_TOKEN_TYPE = "tokenType";
    private static final String CLAIM_SELLER_ID = "sellerId";
    private static final String CLAIM_SCOPES = "scopes";
    private static final String CLAIM_CLIENT_KEY = "clientKey";

    private final JwtProperties jwtProperties;

    public String generateSellerToken(Long sellerId, String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtProperties.getExpirationMs());
        return Jwts.builder()
                .subject(username)
                .claim(CLAIM_TOKEN_TYPE, TokenType.SELLER.name())
                .claim(CLAIM_SELLER_ID, sellerId)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey())
                .compact();
    }

    public String generateApiClientToken(Long sellerId, String clientKey, List<ApiScope> scopes) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtProperties.getExpirationMs());
        String scopesCsv = scopes.stream().map(Enum::name).reduce((a, b) -> a + "," + b).orElse("");
        return Jwts.builder()
                .subject(clientKey)
                .claim(CLAIM_TOKEN_TYPE, TokenType.API_CLIENT.name())
                .claim(CLAIM_SELLER_ID, sellerId)
                .claim(CLAIM_CLIENT_KEY, clientKey)
                .claim(CLAIM_SCOPES, scopesCsv)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey())
                .compact();
    }

    public Object parsePrincipal(String token) {
        Claims claims = parseClaims(token);
        String tokenType = claims.get(CLAIM_TOKEN_TYPE, String.class);
        if (tokenType == null || TokenType.SELLER.name().equals(tokenType)) {
            Long sellerId = claims.get(CLAIM_SELLER_ID, Number.class).longValue();
            return new SellerPrincipal(sellerId, claims.getSubject());
        }
        if (TokenType.API_CLIENT.name().equals(tokenType)) {
            Long sellerId = claims.get(CLAIM_SELLER_ID, Number.class).longValue();
            String clientKey = claims.get(CLAIM_CLIENT_KEY, String.class);
            String scopesCsv = claims.get(CLAIM_SCOPES, String.class);
            List<ApiScope> scopes = scopesCsv == null || scopesCsv.isBlank()
                    ? List.of()
                    : Arrays.stream(scopesCsv.split(","))
                            .map(String::trim)
                            .filter(s -> !s.isEmpty())
                            .map(ApiScope::valueOf)
                            .toList();
            return new ApiClientPrincipal(sellerId, clientKey, scopes);
        }
        throw new IllegalArgumentException("Unknown token type");
    }

    @Deprecated
    public String generateToken(Long sellerId, String username) {
        return generateSellerToken(sellerId, username);
    }

    public SellerPrincipal parseSellerPrincipal(String token) {
        Object principal = parsePrincipal(token);
        if (principal instanceof SellerPrincipal sellerPrincipal) {
            return sellerPrincipal;
        }
        throw new IllegalArgumentException("Token is not a seller token");
    }

    public long getExpirationMs() {
        return jwtProperties.getExpirationMs();
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey secretKey() {
        return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }
}

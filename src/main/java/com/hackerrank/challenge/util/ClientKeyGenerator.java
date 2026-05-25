package com.hackerrank.challenge.util;

import java.security.SecureRandom;
import java.util.Base64;

public final class ClientKeyGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private ClientKeyGenerator() {
    }

    public static String generateKey() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return "sk_" + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String generateSecret() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}

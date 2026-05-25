package com.hackerrank.challenge.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackerrank.challenge.model.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;

final class SecurityResponses {

    private SecurityResponses() {
    }

    static void writeUnauthorized(ObjectMapper objectMapper, HttpServletResponse response) throws IOException {
        write(objectMapper, response, HttpStatus.UNAUTHORIZED, "AUTHENTICATION_ERROR", "Authentication required");
    }

    static void writeForbidden(ObjectMapper objectMapper, HttpServletResponse response, String message) throws IOException {
        write(objectMapper, response, HttpStatus.FORBIDDEN, "ACCESS_DENIED", message);
    }

    private static void write(
            ObjectMapper objectMapper,
            HttpServletResponse response,
            HttpStatus status,
            String error,
            String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErrorResponse body = new ErrorResponse();
        body.setStatus(status.value());
        body.setError(error);
        body.setMessage(message);
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}

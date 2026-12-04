package com.expenseflow.api.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "unit-test-secret-that-is-at-least-32-bytes";

    @Test
    void refusesToStartWithoutAStrongSecret() {
        assertThatThrownBy(() -> new JwtService("", 120)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new JwtService("too-short", 120)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void aTokenItIssuedNamesTheUser() {
        JwtService jwt = new JwtService(SECRET, 120);
        assertThat(jwt.emailFrom(jwt.issue("ann@example.com", "Ann"))).contains("ann@example.com");
    }

    @Test
    void tamperedOrForeignTokensAreRejected() {
        JwtService jwt = new JwtService(SECRET, 120);
        String token = jwt.issue("ann@example.com", "Ann");
        assertThat(jwt.emailFrom(token.substring(0, token.length() - 2) + "xx")).isEmpty();
        String foreign = new JwtService("another-secret-that-is-at-least-32-bytes", 120).issue("ann@example.com", "Ann");
        assertThat(jwt.emailFrom(foreign)).isEmpty();
    }

    @Test
    void expiredTokensAreRejected() {
        JwtService jwt = new JwtService(SECRET, -1);
        assertThat(jwt.emailFrom(jwt.issue("ann@example.com", "Ann"))).isEmpty();
    }
}

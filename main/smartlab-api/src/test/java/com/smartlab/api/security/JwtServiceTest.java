package com.smartlab.api.security;

import com.smartlab.api.domain.Role;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {
    private static final String SECRET = "dGVzdC1qd3Qtc2VjcmV0LW11c3QtYmUtYXQtbGVhc3QtMzItYnl0ZXMtbG9uZy0xMjM0NTY=";

    @Test
    void issuesTokenWithExpectedSubject() {
        JwtService service = new JwtService(SECRET, 60);
        String token = service.issue("student@example.edu", Role.STUDENT);

        assertThat(service.subject(token)).isEqualTo("student@example.edu");
        assertThat(service.isValid(token)).isTrue();
    }
}

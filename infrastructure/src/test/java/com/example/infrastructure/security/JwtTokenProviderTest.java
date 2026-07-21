package com.example.infrastructure.security;

import com.example.domain.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtException;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JwtTokenProvider")
class JwtTokenProviderTest {
    private static final String SECRET = "unit-test-secret-with-at-least-32-bytes";

    @Test
    @DisplayName("issues a signed token with the expected claims and expiration")
    void generatesValidToken() {
        var security = new SecurityBeansConfig(SECRET);
        var provider = new JwtTokenProvider(security.jwtEncoder(), 3600);
        var user = User.register("user@example.com", "password-hash");

        var result = provider.generate(user);
        var jwt = security.jwtDecoder().decode(result.token());

        assertThat(result.expiresIn()).isEqualTo(3600);
        assertThat(jwt.getIssuer().toString()).isEqualTo(JwtTokenProvider.ISSUER);
        assertThat(jwt.getSubject()).isEqualTo(user.getId().value().toString());
        assertThat(jwt.getClaimAsString("email")).isEqualTo("user@example.com");
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofHours(1));
    }

    @Test
    @DisplayName("rejects a token signed with a different secret")
    void rejectsTokenWithInvalidSignature() {
        var issuerSecurity = new SecurityBeansConfig(SECRET);
        var otherSecurity = new SecurityBeansConfig("another-unit-test-secret-with-32-bytes");
        var provider = new JwtTokenProvider(issuerSecurity.jwtEncoder(), 3600);
        var token = provider.generate(User.register("user@example.com", "password-hash")).token();

        assertThatThrownBy(() -> otherSecurity.jwtDecoder().decode(token))
                .isInstanceOf(JwtException.class);
    }
}

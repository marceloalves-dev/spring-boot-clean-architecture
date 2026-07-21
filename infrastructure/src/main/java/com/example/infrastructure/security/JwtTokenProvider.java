package com.example.infrastructure.security;

import com.example.application.dto.AuthResult;
import com.example.application.port.out.TokenProvider;
import com.example.domain.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class JwtTokenProvider implements TokenProvider {
    static final String ISSUER = "https://clean-architecture.local";

    private final JwtEncoder jwtEncoder;
    private final long expirationSeconds;

    public JwtTokenProvider(
            JwtEncoder jwtEncoder,
            @Value("${app.jwt.expiration:3600}") long expirationSeconds
    ) {
        this.jwtEncoder = jwtEncoder;
        this.expirationSeconds = expirationSeconds;
    }

    @Override
    public AuthResult generate(User user) {
        var now = Instant.now();

        var claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirationSeconds))
                .subject(user.getId().value().toString())
                .claim("email", user.getEmail())
                .build();

        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        var token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AuthResult(token, expirationSeconds);
    }
}

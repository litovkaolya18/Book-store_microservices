
package com.bookstore.user.service;

import com.bookstore.user.entity.User;

import org.springframework.stereotype.Service;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    public JwtService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    // Создание токена пользователя
    public String generateToken(User user) {

        Instant now = Instant.now();

        // Данные, которые будут записаны в токен
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("bookstore")
                .issuedAt(now)
                .expiresAt(now.plus(1, ChronoUnit.HOURS))
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("name", user.getFullName())
                .build();

        // Алгоритм подписи токена
        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        // Создаём и возвращаем токен
        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}

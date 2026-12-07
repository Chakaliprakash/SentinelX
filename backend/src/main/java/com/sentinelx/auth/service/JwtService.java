package com.sentinelx.auth.service;

import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    private final SecretKey key;
    private final long lifetimeSeconds;

    public JwtService(@Value("${security.jwt.secret}") String secret,
                      @Value("${security.jwt.expiration-seconds:900}") long lifetimeSeconds) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.lifetimeSeconds = lifetimeSeconds;
    }

    public String issue(UserDetails user) {
        Instant now = Instant.now();
        return Jwts.builder().subject(user.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(lifetimeSeconds)))
                .signWith(key).compact();
    }

    public String subject(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().getSubject();
    }

    public boolean valid(String token, UserDetails user) {
        try {
            return user.getUsername().equals(subject(token));
        } catch (RuntimeException exception) {
            return false;
        }
    }

    public long lifetimeSeconds() {
        return lifetimeSeconds;
    }
}
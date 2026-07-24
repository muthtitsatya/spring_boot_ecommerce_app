package com.ecommerce.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Component
@EnableConfigurationProperties(JwtProperties.class)
public class JwtService {

	private final JwtProperties properties;
	private final SecretKey key;

	@Autowired
	public JwtService(JwtProperties properties) {
		this.properties = properties;
		this.key = Keys.hmacShaKeyFor(properties.getSecret().getBytes(java.nio.charset.StandardCharsets.UTF_8));
	}

	public String generateAccessToken(String userId, String email, String role) {
		return generateToken(userId, email, role, "access", properties.getAccessTokenTtlSeconds());
	}

	public String generateRefreshToken(String userId, String email, String role) {
		return generateToken(userId, email, role, "refresh", properties.getRefreshTokenTtlSeconds());
	}

	private String generateToken(String userId, String email, String role, String type, long ttlSeconds) {
		Instant now = Instant.now();
		return Jwts.builder()
				.subject(userId)
				.claim("email", email)
				.claim("role", role)
				.claim("type", type)
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plusSeconds(ttlSeconds)))
				.signWith(key)
				.compact();
	}

	public Claims parseClaims(String token) {
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	public boolean isValid(String token) {
		try {
			parseClaims(token);
			return true;
		} catch (Exception ex) {
			return false;
		}
	}
}

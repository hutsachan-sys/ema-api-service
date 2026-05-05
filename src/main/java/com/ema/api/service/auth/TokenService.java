package com.ema.api.service.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ema.api.config.JwtProperties;
import com.ema.api.domain.auth.RefreshTokenEntity;
import com.ema.api.domain.user.UserLoginEntity;
import com.ema.api.repository.RefreshTokenRepository;
import com.ema.api.repository.UserLoginRepository;
import com.ema.api.repository.UserRoleRepository;

@Service
public class TokenService {
	private static final SecureRandom RNG = new SecureRandom();
	private static final HexFormat HEX = HexFormat.of();

	private final JwtProperties jwtProperties;
	private final JwtEncoder jwtEncoder;
	private final RefreshTokenRepository refreshTokenRepository;
	private final UserLoginRepository userLoginRepository;
	private final UserRoleRepository userRoleRepository;

	public TokenService(JwtProperties jwtProperties, JwtEncoder jwtEncoder, RefreshTokenRepository refreshTokenRepository,
			UserLoginRepository userLoginRepository, UserRoleRepository userRoleRepository) {
		this.jwtProperties = jwtProperties;
		this.jwtEncoder = jwtEncoder;
		this.refreshTokenRepository = refreshTokenRepository;
		this.userLoginRepository = userLoginRepository;
		this.userRoleRepository = userRoleRepository;
	}

	@Transactional
	public TokenPair issueTokens(Authentication authentication) {
		UserLoginEntity user = userLoginRepository.findByUserName(authentication.getName())
				.orElseThrow(() -> new IllegalStateException("User not found: " + authentication.getName()));

		Instant now = Instant.now();
		Instant accessExp = now.plus(jwtProperties.getAccessTokenTtl());
		Instant refreshExp = now.plus(jwtProperties.getRefreshTokenTtl());

		List<String> roles = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.filter(a -> a != null && !a.isBlank())
				.map(a -> a.startsWith("ROLE_") ? a.substring("ROLE_".length()) : a)
				.distinct()
				.sorted()
				.toList();

		String accessToken = encodeAccessToken(authentication.getName(), roles, now, accessExp);

		String refreshToken = randomToken();
		String refreshHash = sha256Hex(refreshToken);
		RefreshTokenEntity entity = new RefreshTokenEntity();
		entity.setUserId(user.getUserId());
		entity.setTokenHash(refreshHash);
		entity.setExpiresAt(refreshExp);
		refreshTokenRepository.save(entity);

		return new TokenPair("Bearer", accessToken, accessExp, refreshToken, refreshExp);
	}

	@Transactional
	public TokenPair rotateRefreshToken(String refreshToken) {
		Instant now = Instant.now();
		String hash = sha256Hex(refreshToken);

		RefreshTokenEntity existing = refreshTokenRepository.findByTokenHash(hash)
				.orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));

		if (existing.getRevokedAt() != null) {
			throw new IllegalArgumentException("Refresh token revoked");
		}
		if (existing.getExpiresAt().isBefore(now)) {
			throw new IllegalArgumentException("Refresh token expired");
		}

		existing.setRevokedAt(now);
		refreshTokenRepository.save(existing);

		UserLoginEntity user = userLoginRepository.findById(existing.getUserId())
				.orElseThrow(() -> new IllegalStateException("User not found for refresh token"));

		List<String> roles = userRoleRepository.findRoleNamesByUserId(user.getUserId()).stream()
				.filter(r -> r != null && !r.isBlank())
				.map(r -> r.startsWith("ROLE_") ? r.substring("ROLE_".length()) : r)
				.distinct()
				.sorted()
				.toList();

		Instant accessExp = now.plus(jwtProperties.getAccessTokenTtl());
		Instant refreshExp = now.plus(jwtProperties.getRefreshTokenTtl());

		String accessToken = encodeAccessToken(user.getUserName(), roles, now, accessExp);

		String newRefresh = randomToken();
		RefreshTokenEntity rotated = new RefreshTokenEntity();
		rotated.setUserId(user.getUserId());
		rotated.setTokenHash(sha256Hex(newRefresh));
		rotated.setExpiresAt(refreshExp);
		refreshTokenRepository.save(rotated);

		return new TokenPair("Bearer", accessToken, accessExp, newRefresh, refreshExp);
	}

	public String encodeAccessToken(String username, List<String> roles, Instant issuedAt, Instant expiresAt) {
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(jwtProperties.getIssuer())
				.subject(username)
				.issuedAt(issuedAt)
				.expiresAt(expiresAt)
				.claim("roles", roles)
				.build();

		JwsHeader headers = JwsHeader.with(() -> "HS256").build();
		return jwtEncoder.encode(JwtEncoderParameters.from(headers, claims)).getTokenValue();
	}

	private static String randomToken() {
		byte[] bytes = new byte[32];
		RNG.nextBytes(bytes);
		return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private static String sha256Hex(String token) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] digest = md.digest(token.getBytes(StandardCharsets.UTF_8));
			return HEX.formatHex(digest);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 not available", e);
		}
	}
}

package com.ema.api.service.auth;

import java.time.Instant;

public record TokenPair(
		String tokenType,
		String accessToken,
		Instant accessTokenExpiresAt,
		String refreshToken,
		Instant refreshTokenExpiresAt) {
}


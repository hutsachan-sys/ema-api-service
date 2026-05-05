package com.ema.api.web;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ema.api.service.auth.TokenPair;
import com.ema.api.service.auth.TokenService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final AuthenticationManager authenticationManager;
	private final TokenService tokenService;

	public AuthController(AuthenticationManager authenticationManager, TokenService tokenService) {
		this.authenticationManager = authenticationManager;
		this.tokenService = tokenService;
	}

	@PostMapping("/login")
	public TokenResponse login(@Valid @RequestBody LoginRequest request) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.username(), request.password()));
		return TokenResponse.from(tokenService.issueTokens(authentication));
	}

	@PostMapping("/refresh")
	public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
		return TokenResponse.from(tokenService.rotateRefreshToken(request.refreshToken()));
	}

	@GetMapping("/me")
	public MeResponse me(Authentication authentication) {
		List<String> roles = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.sorted()
				.toList();
		return new MeResponse(authentication.getName(), roles);
	}

	public record LoginRequest(String companyName, @NotBlank String username, @NotBlank String password) {
	}

	public record RefreshRequest(@NotBlank String refreshToken) {
	}

	public record TokenResponse(
			String tokenType,
			String accessToken,
			long accessTokenExpiresAtEpochSeconds,
			String refreshToken,
			long refreshTokenExpiresAtEpochSeconds) {

		static TokenResponse from(TokenPair pair) {
			return new TokenResponse(
					pair.tokenType(),
					pair.accessToken(),
					pair.accessTokenExpiresAt().getEpochSecond(),
					pair.refreshToken(),
					pair.refreshTokenExpiresAt().getEpochSecond());
		}
	}

	public record MeResponse(String username, List<String> roles) {
	}
}

package com.ema.api.service.security;

import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ema.api.domain.user.UserLoginEntity;
import com.ema.api.repository.UserLoginRepository;
import com.ema.api.repository.UserRoleRepository;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {
	private final UserLoginRepository userLoginRepository;
	private final UserRoleRepository userRoleRepository;

	public DatabaseUserDetailsService(UserLoginRepository userLoginRepository, UserRoleRepository userRoleRepository) {
		this.userLoginRepository = userLoginRepository;
		this.userRoleRepository = userRoleRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		UserLoginEntity user = userLoginRepository.findByUserName(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

		List<GrantedAuthority> authorities = userRoleRepository.findRoleNamesByUserId(user.getUserId()).stream()
				.filter(r -> r != null && !r.isBlank())
				.map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
				.map(SimpleGrantedAuthority::new)
				.map(a -> (GrantedAuthority) a)
				.toList();

		return User.builder()
				.username(user.getUserName())
				.password(user.getPassword())
				.disabled(!flagOrTrue(user.getEnabled()))
				.accountExpired(!flagOrTrue(user.getAccountNonExpired()))
				.accountLocked(!flagOrTrue(user.getAccountNonLocked()))
				.credentialsExpired(!flagOrTrue(user.getCredentialsNonExpired()))
				.authorities(authorities)
				.build();
	}

	private static boolean flagOrTrue(Boolean v) {
		return v == null || Boolean.TRUE.equals(v);
	}
}

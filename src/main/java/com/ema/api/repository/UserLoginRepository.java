package com.ema.api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ema.api.domain.user.UserLoginEntity;

public interface UserLoginRepository extends JpaRepository<UserLoginEntity, Long> {
	Optional<UserLoginEntity> findByUserName(String userName);
}


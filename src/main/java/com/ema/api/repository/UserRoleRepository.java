package com.ema.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ema.api.domain.role.UserRoleEntity;
import com.ema.api.domain.role.UserRoleId;

public interface UserRoleRepository extends JpaRepository<UserRoleEntity, UserRoleId> {
	@Query("""
			select r.roleName
			from UserRoleEntity ur
			join RoleEntity r on r.roleId = ur.id.roleId
			where ur.id.userId = :userId
			""")
	List<String> findRoleNamesByUserId(@Param("userId") Long userId);
}


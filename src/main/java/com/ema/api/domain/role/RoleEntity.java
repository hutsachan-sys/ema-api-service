package com.ema.api.domain.role;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ROLE")
public class RoleEntity {
	@Id
	@Column(name = "ROLE_ID", nullable = false)
	private Long roleId;

	@Column(name = "CREATED_AT")
	private Instant createdAt;

	@Column(name = "CREATED_BY")
	private Long createdBy;

	@Column(name = "MODIFIED_AT")
	private Instant modifiedAt;

	@Column(name = "MODIFIED_BY")
	private Long modifiedBy;

	@Column(name = "ROLE_DISPLAY", length = 100)
	private String roleDisplay;

	@Column(name = "ROLE_NAME", nullable = false, length = 30)
	private String roleName;
}


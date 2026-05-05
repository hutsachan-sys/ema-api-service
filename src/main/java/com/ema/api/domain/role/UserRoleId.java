package com.ema.api.domain.role;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@Embeddable
public class UserRoleId implements Serializable {
	@Column(name = "USER_ID", nullable = false)
	private Long userId;

	@Column(name = "ROLE_ID", nullable = false)
	private Long roleId;
}


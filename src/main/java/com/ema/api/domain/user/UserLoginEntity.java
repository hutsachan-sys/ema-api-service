package com.ema.api.domain.user;

import java.time.LocalDate;

import com.ema.api.domain.base.AuditedEntity;
import com.ema.api.domain.converter.NumberBooleanConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "USER_LOGIN")
public class UserLoginEntity extends AuditedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "USER_ID", nullable = false)
	private Long userId;

	@Convert(converter = NumberBooleanConverter.class)
	@Column(name = "ACCOUNT_NON_EXPIRED", nullable = false)
	private Boolean accountNonExpired;

	@Convert(converter = NumberBooleanConverter.class)
	@Column(name = "ACCOUNT_NON_LOCKED", nullable = false)
	private Boolean accountNonLocked;

	@Convert(converter = NumberBooleanConverter.class)
	@Column(name = "CREDENTIALS_NON_EXPIRED", nullable = false)
	private Boolean credentialsNonExpired;

	@Convert(converter = NumberBooleanConverter.class)
	@Column(name = "ENABLED", nullable = false)
	private Boolean enabled;

	@Column(name = "PASSWORD", nullable = false, length = 128)
	private String password;

	@Column(name = "USER_NAME", nullable = false, length = 200)
	private String userName;

	@Column(name = "BRANCH_ID", nullable = false, length = 100)
	private String branchId;

	@Column(name = "PROID", length = 200)
	private String proid;

	@Column(name = "NAME", length = 200)
	private String name;

	@Column(name = "SURNAME", length = 200)
	private String surname;

	@Column(name = "MOBILE", length = 100)
	private String mobile;

	@Column(name = "MAIL", length = 200)
	private String mail;

	@Column(name = "SEX", length = 200)
	private String sex;

	@Column(name = "DOB")
	private LocalDate dob;

	@Column(name = "POSITION_NO", length = 200)
	private String positionNo;

	@Column(name = "IMAGEPATH", length = 1500)
	private String imagePath;

	@Column(name = "ROLE_ID", length = 200)
	private String roleId;

	@Column(name = "EMP_NO", length = 200)
	private String empNo;

	@Column(name = "ROLE_MENU", length = 200)
	private String roleMenu;

	@Column(name = "GROUP_ID", length = 200)
	private String groupId;
}

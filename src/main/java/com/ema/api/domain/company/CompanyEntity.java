package com.ema.api.domain.company;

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
@Table(name = "COMPANY")
public class CompanyEntity {
	@Id
	@Column(name = "KEY_ID", nullable = false)
	private Long keyId;

	@Column(name = "COMPANY_NAME", length = 200)
	private String companyName;

	@Column(name = "STATUS")
	private Integer status;

	@Column(name = "UUID", length = 200)
	private String uuid;
}


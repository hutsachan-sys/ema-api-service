package com.ema.api.domain.menu;

import jakarta.persistence.Column;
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
@Table(name = "MENU")
public class MenuEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "MENU_ID", nullable = false)
	private Long menuId;

	@Column(name = "MENU_PATH", length = 128)
	private String menuPath;

	@Column(name = "ICON_MENU", length = 128)
	private String iconMenu;

	@Column(name = "MENU_LO", length = 200)
	private String menuLo;

	@Column(name = "STATUS", length = 200)
	private String status;

	@Column(name = "ROLE_USER", length = 200)
	private String roleUser;

	@Column(name = "ROLE_ADMIN", length = 200)
	private String roleAdmin;
}

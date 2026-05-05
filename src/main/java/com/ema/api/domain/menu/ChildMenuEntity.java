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
@Table(name = "CHILD_MENU")
public class ChildMenuEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CHILD_MENU_ID", nullable = false)
	private Long childMenuId;

	@Column(name = "CHILD_MENU_PATH", length = 128)
	private String childMenuPath;

	@Column(name = "CHILD_MENU_ICON", length = 128)
	private String childMenuIcon;

	@Column(name = "CHILD_MENU_LO", length = 200)
	private String childMenuLo;

	@Column(name = "STATUS", length = 200)
	private String status;

	@Column(name = "CODE", length = 100)
	private String code;

	@Column(name = "MENU_ID", length = 100)
	private String menuId;

	@Column(name = "TYPE_LEVEL", length = 20)
	private String typeLevel;
}

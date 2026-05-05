package com.ema.api.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.web.servlet.MockMvc;

import com.ema.api.service.auth.TokenService;

@SpringBootTest(classes = AuthControllerValidationTest.TestApp.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerValidationTest {

	@SpringBootConfiguration
	@EnableAutoConfiguration(exclude = {
			DataSourceAutoConfiguration.class,
			HibernateJpaAutoConfiguration.class,
			JpaRepositoriesAutoConfiguration.class
	})
	@Import({ AuthController.class, ApiExceptionHandler.class })
	static class TestApp {
	}

	@MockBean
	AuthenticationManager authenticationManager;

	@MockBean
	TokenService tokenService;

	@Autowired
	MockMvc mvc;

	@Test
	void login_blankUsernamePassword_returns400WithErrors() throws Exception {
		mvc.perform(post("/api/auth/login")
						.contentType("application/json")
						.content("""
								{
								  "username": "",
								  "password": ""
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Validation failed"))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.errors").isArray())
				.andExpect(jsonPath("$.errors[?(@.field=='username')]").exists())
				.andExpect(jsonPath("$.errors[?(@.field=='password')]").exists());
	}
}


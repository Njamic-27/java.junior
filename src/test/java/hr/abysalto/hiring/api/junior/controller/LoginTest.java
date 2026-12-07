package hr.abysalto.hiring.api.junior.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LoginTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void loginPageIsShownWithoutLogin() throws Exception {
		this.mockMvc.perform(get("/login"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("<h1>Log in</h1>")))
				.andExpect(content().string(not(containsString("Invalid username or password"))));
	}

	@Test
	void browserIsSentToTheLoginPage() throws Exception {
		this.mockMvc.perform(get("/orders").accept(MediaType.TEXT_HTML))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("**/login"));
	}

	@Test
	void apiStillAnswersWithUnauthorized() throws Exception {
		this.mockMvc.perform(get("/api/orders").accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void correctCredentialsOpenTheOrderList() throws Exception {
		this.mockMvc.perform(formLogin("/login").user("user").password("password"))
				.andExpect(authenticated().withUsername("user"))
				.andExpect(redirectedUrl("/orders"));
	}

	@Test
	void wrongPasswordShowsTheLoginPageWithHighlightedFields() throws Exception {
		this.mockMvc.perform(formLogin("/login").user("user").password("wrong"))
				.andExpect(unauthenticated())
				.andExpect(redirectedUrl("/login?error"));

		this.mockMvc.perform(get("/login").param("error", ""))
				.andExpect(content().string(containsString("Invalid username or password.")))
				.andExpect(content().string(containsString("class=\"form-control is-invalid\"")));
	}

	@Test
	@WithMockUser
	void loggingOutReturnsToTheLoginPage() throws Exception {
		this.mockMvc.perform(get("/orders"))
				.andExpect(content().string(containsString("action=\"/logout\"")));

		this.mockMvc.perform(logout())
				.andExpect(redirectedUrl("/login?logout"));

		this.mockMvc.perform(get("/login").param("logout", ""))
				.andExpect(content().string(containsString("You have been logged out.")));
	}
}

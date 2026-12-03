package hr.abysalto.hiring.api.junior.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Buyer pages against the seeded H2 database. Every test is rolled back.
 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
@Transactional
class BuyerPagesIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void buyerWithoutOrdersCanBeDeleted() throws Exception {
		this.mockMvc.perform(post("/buyer/deleteBuyer/3"))
				.andExpect(redirectedUrl("/buyer/"))
				.andExpect(flash().attribute("message", "Buyer deleted"));

		this.mockMvc.perform(get("/buyer/"))
				.andExpect(content().string(not(containsString("Binks"))));
	}

	@Test
	void buyerWithOrdersIsNotDeleted() throws Exception {
		this.mockMvc.perform(post("/buyer/deleteBuyer/1"))
				.andExpect(redirectedUrl("/buyer/"))
				.andExpect(flash().attribute("error", "Buyer 1 has orders and cannot be deleted"));

		this.mockMvc.perform(get("/buyer/"))
				.andExpect(content().string(containsString("Hutt")));
	}

	@Test
	void buyersCannotBeDeletedWithGet() throws Exception {
		this.mockMvc.perform(get("/buyer/deleteBuyer/3"))
				.andExpect(status().isMethodNotAllowed());
	}

	@Test
	void updateFormOfUnknownBuyerReturnsNotFound() throws Exception {
		this.mockMvc.perform(get("/buyer/showFormForUpdate/999"))
				.andExpect(status().isNotFound());
	}
}

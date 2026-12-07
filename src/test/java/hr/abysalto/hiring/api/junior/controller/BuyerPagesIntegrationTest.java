package hr.abysalto.hiring.api.junior.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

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
	void newBuyerFormIsRendered() throws Exception {
		this.mockMvc.perform(get("/buyer/addnew"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("<title>Buyers</title>")))
				.andExpect(content().string(containsString("Add new buyer")))
				.andExpect(content().string(containsString("name=\"firstName\"")));
	}

	@Test
	void newBuyerIsSavedAndListed() throws Exception {
		this.mockMvc.perform(post("/buyer/save")
						.param("firstName", "Obi-Wan")
						.param("lastName", "Kenobi"))
				.andExpect(redirectedUrl("/buyer/"));

		this.mockMvc.perform(get("/buyer/"))
				.andExpect(content().string(containsString("Kenobi")));
	}

	@Test
	void savingABuyerShowsAMessage() throws Exception {
		this.mockMvc.perform(post("/buyer/save")
						.param("firstName", "Obi-Wan")
						.param("lastName", "Kenobi"))
				.andExpect(flash().attribute("message", "Buyer Obi-Wan Kenobi saved"));
	}

	@Test
	void buyerWithoutNameIsNotSavedAndTheFieldsAreHighlighted() throws Exception {
		this.mockMvc.perform(post("/buyer/save")
						.param("firstName", " ")
						.param("lastName", ""))
				.andExpect(status().isOk())
				.andExpect(view().name("buyer/form"))
				.andExpect(model().attributeHasFieldErrors("buyer", "firstName", "lastName"))
				.andExpect(content().string(containsString("Check the highlighted fields.")))
				.andExpect(content().string(containsString("class=\"form-control is-invalid\"")));

		this.mockMvc.perform(get("/buyer/"))
				.andExpect(content().string(containsString("5 buyers")));
	}

		@Test
	void updateFormShowsExistingBuyer() throws Exception {
		this.mockMvc.perform(get("/buyer/showFormForUpdate/2"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Update buyer")))
				.andExpect(content().string(containsString("value=\"Skywalker\"")));
	}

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

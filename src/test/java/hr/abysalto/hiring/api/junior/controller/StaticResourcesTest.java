package hr.abysalto.hiring.api.junior.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Styles and scripts are public (the login page needs them), the pages are not.
 */
@SpringBootTest
@AutoConfigureMockMvc
class StaticResourcesTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void stylesAndScriptsAreServedWithoutLogin() throws Exception {
		this.mockMvc.perform(get("/css/app.css")).andExpect(status().isOk());
		this.mockMvc.perform(get("/js/app.js")).andExpect(status().isOk());
		this.mockMvc.perform(get("/webjars/bootstrap/css/bootstrap.min.css")).andExpect(status().isOk());
		this.mockMvc.perform(get("/webjars/bootstrap/js/bootstrap.bundle.min.js")).andExpect(status().isOk());
		this.mockMvc.perform(get("/webjars/bootstrap-icons/font/bootstrap-icons.min.css")).andExpect(status().isOk());
	}

	@Test
	void pagesStillRequireLogin() throws Exception {
		this.mockMvc.perform(get("/orders")).andExpect(status().is4xxClientError());
	}
}

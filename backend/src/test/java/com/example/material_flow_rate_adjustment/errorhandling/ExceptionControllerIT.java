package com.example.material_flow_rate_adjustment.errorhandling;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.commontest.LoggerSetUp;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ExceptionControllerIT extends LoggerSetUp{
	@Autowired
	private MockMvc mockMvc;

	@Override
	protected Class<?> targetClass() {
		return ExceptionController.class;
	}
	
	@Override
	@BeforeEach
	protected void setUp() {
		super.setUp();
		Authentication auth = new UsernamePasswordAuthenticationToken("1", null, AuthorityUtils.createAuthorityList("ROLE_" + AccountRole.ADMIN.name()));
		SecurityContextHolder.getContext().setAuthentication(auth);
	}
	
	@Override
	@AfterEach
	protected void tearDown() {
		assertNotEmptyErrorLog();
		super.tearDown();
		SecurityContextHolder.clearContext();
	}
	
	@Test
	@Transactional
	void handleHttpMessageNotReadable() throws Exception {
		mockMvc.perform(post("/api/user/1")
							.contentType(MediaType.APPLICATION_JSON)
							.content("{}"))
			.andExpect(status().isUnprocessableContent());
	}
	
	@Test
	@Transactional
	void handleMethodArgumentTypeMismatch() throws Exception {
		mockMvc.perform(post("/api/user/dummy")
							.contentType(MediaType.APPLICATION_JSON)
							.content(body("", "", AccountRole.MANAGER, false)))
			.andExpect(status().isUnprocessableContent());
	}
	
	@Test
	@Transactional
	void handleValidationExceptions() throws Exception {
		mockMvc.perform(post("/api/user/1")
							.contentType(MediaType.APPLICATION_JSON)
							.content(body("", "dummy_dummy_dummy", AccountRole.MANAGER, false)))
			.andExpect(status().isUnprocessableContent());
	}
	
	@Test
	@Transactional
	void handleSentenceException() throws Exception {
		mockMvc.perform(post("/api/user/1")
							.contentType(MediaType.APPLICATION_JSON)
							.content(body("", "", AccountRole.ADMIN, false)))
			.andExpect(status().isUnprocessableContent());
	}
	
	@Test
	@Transactional
	void handleDataBaseException() throws Exception {
		mockMvc.perform(post("/api/user/1")
							.contentType(MediaType.APPLICATION_JSON)
							.content(body("", "", AccountRole.MANAGER, true)))
			.andExpect(status().isConflict());
	}
	
	@Test
	@Transactional
	void handleNotFindException() throws Exception {
		mockMvc.perform(post("/api/user/0")
							.contentType(MediaType.APPLICATION_JSON)
							.content(body("", "", AccountRole.MANAGER, false)))
			.andExpect(status().isNotFound());
	}
	
	String body(String newLoginName, String newDisplayedName, AccountRole newRole, boolean isDeleted) {
		return """
				{
					"newLoginName": "%s",
					"newDisplayedName": "%s",
					"newRole": "%s",
					"isDeleted": %b
				}
				""".formatted(newLoginName, newDisplayedName, newRole.name(), isDeleted);
	}
}
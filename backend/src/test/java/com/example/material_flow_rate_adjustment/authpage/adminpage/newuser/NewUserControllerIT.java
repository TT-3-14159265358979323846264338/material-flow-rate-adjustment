package com.example.material_flow_rate_adjustment.authpage.adminpage.newuser;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.commontest.BaseControllerIT;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class NewUserControllerIT extends BaseControllerIT{
	private static final String DUMMY_LOGIN_USER = "NLU";
	private static final String DUMMY_DISPLAYED_USER = "NDU";
	private static final AccountRole DUMMY_ROLE = AccountRole.ADMIN;
	
	@Autowired
	private AccountRepository accountRepository;
	
	@Test
	@Transactional
	void correctUser() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		mockMvc.perform(post("/api/user")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body(DUMMY_LOGIN_USER, DUMMY_DISPLAYED_USER, DUMMY_ROLE)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.password").isNotEmpty());
		clear();
		List<AccountSQL> resultMaterial = accountRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
		//親クラスで3つ、AccountInitializerで1つ追加でアカウントを事前作成している
		//PasswordEncoderは一致させるのが困難なので、無視に追加する
		assertThat(resultMaterial)
			.hasSize(5)
			.last()
			.usingRecursiveComparison()
			.ignoringFields("id", "password", "updatedDate", "createdDate")
			.isEqualTo(expectedChange());
	}
	
	AccountSQL expectedChange() {
		return AccountSQL.builder()
				.loginUser(DUMMY_LOGIN_USER)
				.displayedUser(DUMMY_DISPLAYED_USER)
				.role(DUMMY_ROLE)
				.hasDeleted(false)
				.build();
	}
	
	@ParameterizedTest
	@MethodSource("roleSource")
	@Transactional
	void accessRestrictions(int index, AccountRole role) throws Exception {
		setAuthentication(accountIds.get(index), role);
		assertAccessRestrictions(post("/api/user")
									.contentType(MediaType.APPLICATION_JSON)
									.content(body(DUMMY_LOGIN_USER, DUMMY_DISPLAYED_USER, DUMMY_ROLE)));
	}
	
	static Stream<Arguments> roleSource(){
		return Stream.of(Arguments.of(1, AccountRole.USER), Arguments.of(2, AccountRole.MANAGER));
	}
	
	@Test
	@Transactional
	void validBody() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		assertValid(post("/api/user")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body("", "", DUMMY_ROLE)));
	}
	
	String body(String loginName, String displayedName, AccountRole role) {
		return """
				{
					"loginName": "%s",
					"displayedName": "%s",
					"role": "%s"
				}
				""".formatted(loginName, displayedName, role.name());
	}
}
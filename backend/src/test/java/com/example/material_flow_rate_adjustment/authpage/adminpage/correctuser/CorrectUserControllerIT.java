package com.example.material_flow_rate_adjustment.authpage.adminpage.correctuser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.commontest.BaseCorrectControllerIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class CorrectUserControllerIT extends BaseCorrectControllerIT{
	private static final String DUMMY_LOGIN_USER = "NLU";
	private static final String DUMMY_DISPLAYED_USER = "NDU";
	private static final AccountRole DUMMY_ROLE = AccountRole.MANAGER;
	
	@Autowired
	private AccountRepository accountRepository;
	
	@Autowired
	private EntityManager entityManager;
	
	@Autowired
	private MockMvc mockMvc;
	
	private List<AccountSQL> accounts;

	@Override
	protected EntityManager entityManager() {
		return entityManager;
	}
	
	@Override
	protected MockMvc mockMvc(){
		return mockMvc;
	}
	
	@BeforeEach
	void setUp() {
		accounts = accountRepository.saveAll(List.of(DefaultAccount.DUMMY_0.getSQL(), DefaultAccount.DUMMY_2.getSQL(), DefaultAccount.DUMMY_4.getSQL()));
		clear();
	}
	
	@ParameterizedTest
	@MethodSource("correctSource")
	@Transactional
	void correctUser(boolean hasDeleted, Function<AccountSQL, AccountSQL> userFunction) throws Exception {
		setAuthentication(accounts.get(0).getId(), AccountRole.ADMIN);
		mockMvcPerform(post("/api/user/" + accounts.get(1).getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content(body(DUMMY_LOGIN_USER, DUMMY_DISPLAYED_USER, DUMMY_ROLE, hasDeleted)));
		assertSQL(accountRepository, accounts.get(1).getId(), userFunction.apply(accounts.get(1)));
	}
	
	static Stream<Arguments> correctSource(){
		Function<AccountSQL, AccountSQL> expectedChange = CorrectUserControllerIT::expectedChange;
		Function<AccountSQL, AccountSQL> expectedDelete = CorrectUserControllerIT::expectedDelete;
		return Stream.of(Arguments.of(false, expectedChange), Arguments.of(true, expectedDelete));
	}
	
	static AccountSQL expectedChange(AccountSQL account) {
		return AccountSQL.builder()
				.id(account.getId())
				.loginUser(DUMMY_LOGIN_USER)
				.displayedUser(DUMMY_DISPLAYED_USER)
				.role(DUMMY_ROLE)
				.password(account.getPassword())
				.hasDeleted(false)
				.build();
	}
	
	static AccountSQL expectedDelete(AccountSQL account) {
		return AccountSQL.builder()
				.id(account.getId())
				.loginUser(account.getLoginUser())
				.displayedUser(account.getDisplayedUser())
				.role(account.getRole())
				.password(account.getPassword())
				.hasDeleted(true)
				.build();
	}
	
	@ParameterizedTest
	@MethodSource("roleSource")
	@Transactional
	void accessRestrictions(int index, AccountRole role) throws Exception {
		setAuthentication(accounts.get(index).getId(), role);
		assertAccessRestrictions(post("/api/user/" + accounts.get(0).getId())
											.contentType(MediaType.APPLICATION_JSON)
											.content(body(DUMMY_LOGIN_USER, DUMMY_DISPLAYED_USER, DUMMY_ROLE, false)));
	}
	
	static Stream<Arguments> roleSource(){
		return Stream.of(Arguments.of(1, AccountRole.USER), Arguments.of(2, AccountRole.MANAGER));
	}
	
	@Test
	@Transactional
	void validBody() throws Exception {
		setAuthentication(accounts.get(0).getId(), AccountRole.ADMIN);
		assertValid(post("/api/user/" + accounts.get(0).getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content(body(null, "dummy_dummy_dummy", DUMMY_ROLE, false)));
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
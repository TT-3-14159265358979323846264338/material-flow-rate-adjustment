package com.example.material_flow_rate_adjustment.logindata;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.commontest.BaseManager;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LoginControllerIT extends BaseManager{
	@Autowired
	private AccountRepository accountRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private EntityManager entityManager;
	
	@Autowired
	private MockMvc mockMvc;

	@Override
	protected EntityManager entityManager() {
		return entityManager;
	}
	
	@BeforeEach
	void setUp() {
		accountRepository.saveAll(List.of(
				DefaultAccount.DUMMY_0.getSQLEncodePass(passwordEncoder), 
				DefaultAccount.DUMMY_8.getSQLEncodePass(passwordEncoder)));
		clear();
	}
	
	@Test
	@Transactional
	void provideToken() throws Exception {
		String result = mockMvc.perform(post("/api/login")
							.contentType(MediaType.APPLICATION_JSON)
							.content(body(DefaultAccount.DUMMY_0.getLoginUser(), DefaultAccount.DUMMY_0.getPassword())))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		assertThat(result).isNotBlank();
	}
	
	@ParameterizedTest
	@MethodSource("defaultData")
	@Transactional
	void errorCertification(String user, String password) throws Exception {
		mockMvc.perform(post("/api/login")
							.contentType(MediaType.APPLICATION_JSON)
							.content(body(user, password)))
					.andExpect(status().isForbidden());
	}
	
	static Stream<Arguments> defaultData(){
		return Stream.of(
				Arguments.of(DefaultAccount.DUMMY_0.getLoginUser(), DefaultAccount.DUMMY_1.getPassword()),
				Arguments.of(DefaultAccount.DUMMY_1.getLoginUser(), DefaultAccount.DUMMY_0.getPassword()),
				Arguments.of(DefaultAccount.DUMMY_8.getLoginUser(), DefaultAccount.DUMMY_8.getPassword()));
	}
	
	String body(String user, String password) {
		return """
				{
					"user": "%s",
					"password": "%s"
				}
				""".formatted(user, password);
	}
}
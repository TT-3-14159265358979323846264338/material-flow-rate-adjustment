package com.example.material_flow_rate_adjustment.authpage.commonpage.correctpassword;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.commontest.BaseCorrectControllerIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class CorrectPasswordControllerIT extends BaseCorrectControllerIT{
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Override
	@BeforeEach
	protected void setUp() {
		AccountSQL accounts = accountRepository.save(DefaultAccount.DUMMY_0.getSQLEncodePass(passwordEncoder));
		clear();
		accountIds = List.of(accounts.getId());
	}
	
	@Test
	@Transactional
	void correctPassword() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		mockMvcPerform(post("/api/password")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body(DefaultAccount.DUMMY_0.getPassword(), "dummy")));
		String newPass = accountRepository.findById(accountIds.get(0)).get().getPassword();
		assertThat(passwordEncoder.matches("dummy", newPass)).isTrue();
	}
	
	@ParameterizedTest
	@ValueSource(strings = {"", " ", "　", "<", ">", "!", "?", ".", ","})
	@Transactional
	void validBody(String pass) throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		assertValid(post("/api/password")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body(pass, pass)));
	}
	
	String body(String oldPass, String newPass) {
		return """
				{
					"oldPass": "%s",
					"newPass": "%s"
				}
				""".formatted(oldPass, newPass);
	}
}
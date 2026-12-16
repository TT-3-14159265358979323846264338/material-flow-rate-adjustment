package com.example.material_flow_rate_adjustment.commontest;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import jakarta.servlet.ServletException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

public abstract class BaseControllerIT extends BaseManager{
	@Autowired
	protected MockMvc mockMvc;
	
	@Autowired
	protected AccountRepository accountRepository;
	
	protected List<Integer> accountIds;
	
	@BeforeEach
	protected void setUp() {
		List<AccountSQL> accounts = accountRepository.saveAll(List.of(DefaultAccount.DUMMY_0.getSQL(), DefaultAccount.DUMMY_2.getSQL(), DefaultAccount.DUMMY_4.getSQL()));
		clear();
		accountIds = accounts.stream().map(AccountSQL::getId).toList();
	}
	
	@AfterEach
	protected void tearDown() {
		SecurityContextHolder.clearContext();
	}
	
	protected void setAuthentication(Integer id, AccountRole role) {
		Authentication auth = new UsernamePasswordAuthenticationToken(String.valueOf(id), null, AuthorityUtils.createAuthorityList("ROLE_" + role.name()));
		SecurityContextHolder.getContext().setAuthentication(auth);
	}
	
	protected void assertAccessRestrictions(RequestBuilder requestBuilder) throws Exception {
		assertThatThrownBy(() -> mockMvc.perform(requestBuilder)).isInstanceOf(ServletException.class);
	}
	
	protected void assertValid(RequestBuilder requestBuilder) throws Exception{
		mockMvc.perform(requestBuilder)
			.andExpect(status().isUnprocessableContent());
	}
}
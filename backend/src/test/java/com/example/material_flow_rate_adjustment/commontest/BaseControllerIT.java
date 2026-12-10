package com.example.material_flow_rate_adjustment.commontest;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.Comparator;

import jakarta.servlet.ServletException;

import org.junit.jupiter.api.AfterEach;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.BaseSQL;

public abstract class BaseControllerIT extends BaseManager{
	@AfterEach
	protected void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}
	
	protected void setAuthentication(Integer id, AccountRole role) {
		Authentication auth = new UsernamePasswordAuthenticationToken(String.valueOf(id), null, AuthorityUtils.createAuthorityList("ROLE_" + role.name()));
		SecurityContextHolder.getContext().setAuthentication(auth);
	}
	
	protected abstract MockMvc mockMvc();
	
	protected void mockMvcPerform(RequestBuilder requestBuilder) throws Exception {
		mockMvc().perform(requestBuilder)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.comment").isNotEmpty());
		clear();
	}
	
	protected <T extends BaseSQL, U extends JpaRepository<T, Integer>> void assertSQL(U repository, int id, T expected) {
		T resultMaterial = repository.findById(id).get();
		assertThat(resultMaterial)
			.usingRecursiveComparison()
			.ignoringFields("updatedDate", "createdDate")
			.withComparatorForType(Comparator.nullsFirst(BigDecimal::compareTo), BigDecimal.class)
			.isEqualTo(expected);
	}
	
	protected void assertAccessRestrictions(RequestBuilder requestBuilder) throws Exception {
		assertThatThrownBy(() -> mockMvc().perform(requestBuilder)).isInstanceOf(ServletException.class);
	}
	
	protected void assertValid(RequestBuilder requestBuilder) throws Exception{
		mockMvc().perform(requestBuilder)
			.andExpect(status().isUnprocessableContent());
	}
}
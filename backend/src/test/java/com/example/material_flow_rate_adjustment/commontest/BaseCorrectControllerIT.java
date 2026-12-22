package com.example.material_flow_rate_adjustment.commontest;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.test.web.servlet.RequestBuilder;

import com.example.material_flow_rate_adjustment.savedata.maindata.BaseSQL;

public abstract class BaseCorrectControllerIT extends BaseControllerIT{
	protected void mockMvcPerform(RequestBuilder requestBuilder) throws Exception {
		mockMvc.perform(requestBuilder)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.comment").isNotEmpty());
		clear();
	}
	
	protected <T extends BaseSQL, U extends JpaRepository<T, Integer>> void assertSQL(U repository, int id, T expected) {
		T resultMaterial = repository.findById(id).get();
		assertThat(resultMaterial)
			.usingRecursiveComparison()
			.ignoringFields("updatedDate", "createdDate")
			.ignoringFieldsMatchingRegexes(".*\\$\\$_hibernate_interceptor")
			.withComparatorForType(Comparator.nullsFirst(BigDecimal::compareTo), BigDecimal.class)
			.isEqualTo(expected);
	}
	
	protected <T extends BaseSQL, U extends JpaRepository<T, Integer>> void assertSQL(U repository, T expected) {
		List<T> resultMaterial = repository.findAll();
		assertThat(resultMaterial)
			.hasSize(1)
			.first()
			.usingRecursiveComparison()
			.ignoringFields("id", "updatedDate", "createdDate")
			.ignoringFieldsMatchingRegexes(".*\\$\\$_hibernate_interceptor")
			.withComparatorForType(Comparator.nullsFirst(BigDecimal::compareTo), BigDecimal.class)
			.isEqualTo(expected);
	}
}
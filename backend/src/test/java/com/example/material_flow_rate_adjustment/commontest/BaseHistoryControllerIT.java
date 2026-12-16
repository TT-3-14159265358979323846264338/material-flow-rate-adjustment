package com.example.material_flow_rate_adjustment.commontest;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.example.material_flow_rate_adjustment.authpage.DefaultHistorySortEnum;
import com.example.material_flow_rate_adjustment.authpage.OrderSortEnum;

public abstract class BaseHistoryControllerIT extends BaseControllerIT{
	protected void mockMvcPerform(MockHttpServletRequestBuilder requestBuilder, int size, int firstId, int lastId) throws Exception {
		mockMvc.perform(historyRequestBuilder(requestBuilder, false))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(size))
			.andExpect(jsonPath("$[0].id").value(firstId))
			.andExpect(jsonPath("$[-1].id").value(lastId));
	}
	
	protected void assertAccessRestrictions(MockHttpServletRequestBuilder requestBuilder) throws Exception {
		assertAccessRestrictions(historyRequestBuilder(requestBuilder, false));
	}
	
	protected void assertValid(MockHttpServletRequestBuilder requestBuilder) throws Exception{
		assertValid(historyRequestBuilder(requestBuilder, true));
	}
	
	protected RequestBuilder historyRequestBuilder(MockHttpServletRequestBuilder requestBuilder, boolean existsError) {
		return requestBuilder
				.param("minYear", "0")
				.param("minMonth", "0")
				.param("maxYear", "0")
				.param("maxMonth", "0")
				.param("order", existsError? "": OrderSortEnum.DESCENDING.name())
				.param("target", DefaultHistorySortEnum.DATE.name());
	}
}
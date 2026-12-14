package com.example.material_flow_rate_adjustment.commontest;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.test.web.servlet.RequestBuilder;

public abstract class BaseGetControllerIT extends BaseControllerIT{
	protected void mockMvcPerform(RequestBuilder requestBuilder, int id) throws Exception {
		mockMvc().perform(requestBuilder)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(id));
	}
	
	protected void mockMvcPerform(RequestBuilder requestBuilder, int size, int firstId, int lastId) throws Exception {
		mockMvc().perform(requestBuilder)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(size))
			.andExpect(jsonPath("$[0].id").value(firstId))
			.andExpect(jsonPath("$[-1].id").value(lastId));
	}
}
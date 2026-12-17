package com.example.material_flow_rate_adjustment.authpage.adminpage.newmaterial;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.commontest.BaseCorrectControllerIT;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class NewMaterialControllerIT extends BaseCorrectControllerIT{
	private static final String DUMMY_MATERIAL_NAME = "NN";
	private static final String DUMMY_DESTINATION = "ND";
	private static final BigDecimal DUMMY_BASE = new BigDecimal("20.05");
	private static final String DUMMY_UNIT = "NU";
	
	@Autowired
	private MaterialRepository materialRepository;
	
	@Test
	@Transactional
	void correctMaterial() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		mockMvcPerform(post("/api/material")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body(DUMMY_MATERIAL_NAME, DUMMY_DESTINATION, DUMMY_BASE, DUMMY_UNIT)));
		assertSQL(materialRepository, expectedChange());
	}
	
	MaterialSQL expectedChange() {
		return MaterialSQL.builder()
				.name(DUMMY_MATERIAL_NAME)
				.destination(DUMMY_DESTINATION)
				.base(DUMMY_BASE)
				.unit(DUMMY_UNIT)
				.hasDeleted(false)
				.build();
	}
	
	@ParameterizedTest
	@MethodSource("roleSource")
	@Transactional
	void accessRestrictions(int index, AccountRole role) throws Exception {
		setAuthentication(accountIds.get(index), role);
		assertAccessRestrictions(post("/api/material")
									.contentType(MediaType.APPLICATION_JSON)
									.content(body(DUMMY_MATERIAL_NAME, DUMMY_DESTINATION, DUMMY_BASE, DUMMY_UNIT)));
	}
	
	static Stream<Arguments> roleSource(){
		return Stream.of(Arguments.of(1, AccountRole.USER), Arguments.of(2, AccountRole.MANAGER));
	}
	
	@Test
	@Transactional
	void validBody() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		assertValid(post("/api/material")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body("", "", BigDecimal.ZERO, "")));
	}
	
	String body(String name, String destination, BigDecimal base, String unit) {
		return """
				{
					"name": "%s",
					"destination": "%s",
					"base": %.3f,
					"unit": "%s"
				}
				""".formatted(name, destination, base, unit);
	}
}
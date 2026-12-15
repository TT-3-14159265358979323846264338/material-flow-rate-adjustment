package com.example.material_flow_rate_adjustment.authpage.adminpage.correctmaterial;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.IntFunction;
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
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterial;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class CorrectMaterialControllerIT extends BaseCorrectControllerIT{
	private static final String DUMMY_MATERIAL_NAME = "NN";
	private static final String DUMMY_DESTINATION = "ND";
	private static final BigDecimal DUMMY_BASE = new BigDecimal("20.05");
	private static final String DUMMY_UNIT = "NU";
	
	@Autowired
	private AccountRepository accountRepository;
	
	@Autowired
	private MaterialRepository materialRepository;
	
	@Autowired
	private EntityManager entityManager;
	
	@Autowired
	private MockMvc mockMvc;
	
	private List<Integer> accountIds;
	private Integer materialId;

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
		List<AccountSQL> accounts = accountRepository.saveAll(List.of(DefaultAccount.DUMMY_0.getSQL(), DefaultAccount.DUMMY_2.getSQL(), DefaultAccount.DUMMY_4.getSQL()));
		MaterialSQL material = materialRepository.save(DefaultMaterial.DUMMY_0.getSQL());
		clear();
		accountIds = accounts.stream().map(AccountSQL::getId).toList();
		materialId = material.getId();
	}
	
	@ParameterizedTest
	@MethodSource("correctSource")
	@Transactional
	void correctMaterial(boolean hasDeleted, IntFunction<MaterialSQL> materialFunction) throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		mockMvcPerform(post("/api/material/" + materialId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(body(DUMMY_MATERIAL_NAME, DUMMY_DESTINATION, DUMMY_BASE, DUMMY_UNIT, hasDeleted)));
		assertSQL(materialRepository, materialId, materialFunction.apply(materialId));
	}
	
	static Stream<Arguments> correctSource(){
		IntFunction<MaterialSQL> expectedChange = CorrectMaterialControllerIT::expectedChange;
		IntFunction<MaterialSQL> expectedDelete = CorrectMaterialControllerIT::expectedDelete;
		return Stream.of(Arguments.of(false, expectedChange), Arguments.of(true, expectedDelete));
	}
	
	static MaterialSQL expectedChange(int id) {
		return MaterialSQL.builder()
				.id(id)
				.name(DUMMY_MATERIAL_NAME)
				.destination(DUMMY_DESTINATION)
				.base(DUMMY_BASE)
				.unit(DUMMY_UNIT)
				.hasDeleted(false)
				.build();
	}
	
	static MaterialSQL expectedDelete(int id) {
		return MaterialSQL.builder()
				.id(id)
				.name(DefaultMaterial.DUMMY_0.getName())
				.destination(DefaultMaterial.DUMMY_0.getDestination())
				.base(DefaultMaterial.DUMMY_0.getBase())
				.unit(DefaultMaterial.DUMMY_0.getUnit())
				.hasDeleted(true)
				.build();
	}
	
	@ParameterizedTest
	@MethodSource("roleSource")
	@Transactional
	void accessRestrictions(int index, AccountRole role) throws Exception {
		setAuthentication(accountIds.get(index), role);
		assertAccessRestrictions(post("/api/material/" + materialId)
											.contentType(MediaType.APPLICATION_JSON)
											.content(body(DUMMY_MATERIAL_NAME, DUMMY_DESTINATION, DUMMY_BASE, DUMMY_UNIT, false)));
	}
	
	static Stream<Arguments> roleSource(){
		return Stream.of(Arguments.of(1, AccountRole.USER), Arguments.of(2, AccountRole.MANAGER));
	}
	
	@Test
	@Transactional
	void validBody() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		assertValid(post("/api/material/" + materialId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(body("dummy_dummy_dummy", "", BigDecimal.ZERO , "", false)));
	}
	
	String body(String newName, String newDestination, BigDecimal newBase, String newUnit, boolean isDeleted) {
		return """
				{
					"newName": "%s",
					"newDestination": "%s",
					"newBase": %.3f,
					"newUnit": "%s",
					"isDeleted": %b
				}
				""".formatted(newName, newDestination, newBase, newUnit, isDeleted);
	}
}
package com.example.material_flow_rate_adjustment.authpage.adminpage.getMaterial;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.authpage.OrderSortEnum;
import com.example.material_flow_rate_adjustment.commontest.BaseGetControllerIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.BaseSQLNoJoinColumn;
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
class GetMaterialControllerIT extends BaseGetControllerIT{
	@Autowired
	private AccountRepository accountRepository;
	
	@Autowired
	private MaterialRepository materialRepository;
	
	@Autowired
	private EntityManager entityManager;
	
	@Autowired
	private MockMvc mockMvc;
	
	private List<Integer> accountIds;
	private List<Integer> materialIds;

	@Override
	protected EntityManager entityManager() {
		return entityManager;
	}
	
	@Override
	protected MockMvc mockMvc() {
		return mockMvc;
	}
	
	@BeforeEach
	void setUp() {
		List<AccountSQL> accounts = accountRepository.saveAll(List.of(DefaultAccount.DUMMY_0.getSQL(), DefaultAccount.DUMMY_2.getSQL(), DefaultAccount.DUMMY_4.getSQL()));
		List<MaterialSQL> materials = materialRepository.saveAll(BaseSQLNoJoinColumn.getSQLList(DefaultMaterial.values()))
														.stream()
														.filter(i -> !i.getHasDeleted())
														.toList();
		clear();
		accountIds = accounts.stream().map(AccountSQL::getId).toList();
		materialIds = materials.stream().map(MaterialSQL::getId).toList();
	}
	
	@Test
	@Transactional
	void getSortMaterial() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		mockMvcPerform(get("/api/material")
						.param("order", OrderSortEnum.DESCENDING.name())
						.param("target", MaterialSortEnum.ID.name()),
						2,
						materialIds.getLast(),
						materialIds.getFirst());
	}
	
	@Test
	@Transactional
	void getMaterial() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		mockMvcPerform(get("/api/material/all"), 2, materialIds.getFirst(), materialIds.getLast());
	}
	
	@ParameterizedTest
	@MethodSource("roleSource")
	@Transactional
	void accessRestrictions(int index, AccountRole role) throws Exception {
		setAuthentication(accountIds.get(index), role);
		assertAccessRestrictions(get("/api/material")
									.param("order", OrderSortEnum.ASCENDING.name())
									.param("target", MaterialSortEnum.ID.name()));
	}
	
	static Stream<Arguments> roleSource(){
		return Stream.of(Arguments.of(1, AccountRole.USER), Arguments.of(2, AccountRole.MANAGER));
	}
	
	@Test
	@Transactional
	void validBody() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		assertValid(get("/api/material")
						.param("order", "")
						.param("target", MaterialSortEnum.ID.name()));
	}
}
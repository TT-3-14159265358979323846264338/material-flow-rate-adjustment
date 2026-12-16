package com.example.material_flow_rate_adjustment.authpage.adminpage.historyuser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.commontest.BaseHistoryControllerIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.BaseSQLNoJoinColumn;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccountHistory;
import com.example.material_flow_rate_adjustment.savedata.historydata.AccountHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.AccountHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class HistoryUserControllerIT extends BaseHistoryControllerIT{
	@Autowired
	private AccountHistoryRepository accountHistoryRepository;
	
	private List<Integer> historyIds;
	
	@Override
	@BeforeEach
	protected void setUp() {
		super.setUp();
		List<AccountHistorySQL> histories = accountHistoryRepository.saveAll(BaseSQLNoJoinColumn.getSQLList(DefaultAccountHistory.values()));
		clear();
		historyIds = histories.stream().map(AccountHistorySQL::getId).toList();
	}
	
	@Test
	@Transactional
	void getMaterialHistory() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		//AccountInitializerでIDが1の履歴が作成されている
		mockMvcPerform(get("/api/history/user"), 3, historyIds.getLast(), 1);
	}
	
	@ParameterizedTest
	@MethodSource("roleSource")
	@Transactional
	void accessRestrictions(int index, AccountRole role) throws Exception {
		setAuthentication(accountIds.get(index), role);
		assertAccessRestrictions(get("/api/history/user"));
	}
	
	static Stream<Arguments> roleSource(){
		return Stream.of(Arguments.of(1, AccountRole.USER), Arguments.of(2, AccountRole.MANAGER));
	}
	
	@Test
	@Transactional
	void validBody() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		assertValid(get("/api/history/user"));
	}
}
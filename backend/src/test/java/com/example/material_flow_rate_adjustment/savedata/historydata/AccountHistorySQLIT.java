package com.example.material_flow_rate_adjustment.savedata.historydata;

import java.util.List;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistorySQLIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccountHistory;

@SpringBootTest
@ActiveProfiles("test")
class AccountHistorySQLIT extends BaseHistorySQLIT<AccountHistoryRepository, AccountHistorySQL>{
	@Autowired
	private AccountHistoryRepository accountHistoryRepository;
	
	@Autowired
	private EntityManager entityManager;

	@Override
	protected AccountHistoryRepository repository() {
		return accountHistoryRepository;
	}

	@Override
	protected AccountHistorySQL entity() {
		return DefaultAccountHistory.DUMMY_0.getSQL();
	}

	@Override
	protected EntityManager entityManager() {
		return entityManager;
	}

	@Override
	protected List<String> grantBigDecimalParams() {
		return null;
	}

	@Override
	protected List<String> grantLengthVariableNameInHistory() {
		return List.of(
				"oldLoginUser",
				"newLoginUser",
				"oldDisplayedUser",
				"newDisplayedUser",
				"oldRole",
				"newRole");
	}

	@Override
	protected List<String> grantNotNullVariableNameInHistory() {
		return null;
	}

	@Override
	protected List<String> grantNotUpdateVariableNameInHistory() {
		return List.of(
				"oldLoginUser",
				"newLoginUser",
				"oldDisplayedUser",
				"newDisplayedUser",
				"oldRole",
				"newRole");
	}
}
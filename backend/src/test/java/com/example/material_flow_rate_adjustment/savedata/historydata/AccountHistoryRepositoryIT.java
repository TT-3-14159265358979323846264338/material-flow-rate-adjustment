package com.example.material_flow_rate_adjustment.savedata.historydata;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistoryRepositoryIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccountHistory;

@SpringBootTest
@ActiveProfiles("test")
class AccountHistoryRepositoryIT extends BaseHistoryRepositoryIT<AccountHistoryRepository, AccountHistorySQL, DefaultAccountHistory>{
	@Autowired
	private AccountHistoryRepository accountHistoryRepository;

	@Override
	protected AccountHistoryRepository repository() {
		return accountHistoryRepository;
	}
	
	@Override
	protected DefaultAccountHistory[] targetEnum() {
		return DefaultAccountHistory.values();
	}
}
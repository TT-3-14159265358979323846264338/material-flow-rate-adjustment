package com.example.material_flow_rate_adjustment.savedata.historydata;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistoryRepositoryIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultPlanHistory;

@SpringBootTest
@ActiveProfiles("test")
class PlanHistoryRepositoryIT extends BaseHistoryRepositoryIT<PlanHistoryRepository, PlanHistorySQL, DefaultPlanHistory>{
	@Autowired
	private PlanHistoryRepository planHistoryRepository;
	
	@Override
	protected PlanHistoryRepository repository() {
		return planHistoryRepository;
	}
	
	@Override
	protected DefaultPlanHistory[] targetEnum() {
		return DefaultPlanHistory.values();
	}
}
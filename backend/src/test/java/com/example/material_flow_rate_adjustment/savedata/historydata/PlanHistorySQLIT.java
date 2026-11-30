package com.example.material_flow_rate_adjustment.savedata.historydata;

import java.util.List;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistorySQLIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultPlanHistory;

@SpringBootTest
@ActiveProfiles("test")
class PlanHistorySQLIT extends BaseHistorySQLIT<PlanHistoryRepository, PlanHistorySQL>{
	@Autowired
	private PlanHistoryRepository planHistoryRepository;
	
	@Autowired
	private EntityManager entityManager;

	@Override
	protected PlanHistoryRepository repository() {
		return planHistoryRepository;
	}

	@Override
	protected PlanHistorySQL entity() {
		return DefaultPlanHistory.DUMMY_0.getSQL();
	}

	@Override
	protected EntityManager entityManager() {
		return entityManager;
	}

	@Override
	protected List<String> grantBigDecimalParams() {
		return List.of(
				"oldFlow",
				"newFlow",
				"oldAchievement", 
				"newAchievement",
				"oldShipping",
				"newShipping",
				"oldAdjustment", 
				"newAdjustment", 
				"oldRemaining", 
				"newRemaining");
	}

	@Override
	protected List<String> grantLengthVariableNameInHistory() {
		return List.of(
				"oldName",
				"newName",
				"oldDestination",
				"newDestination");
	}

	@Override
	protected List<String> grantNotNullVariableNameInHistory() {
		return null;
	}

	@Override
	protected List<String> grantNotUpdateVariableNameInHistory() {
		return List.of(
				"oldMaterialId",
				"newMaterialId",
				"oldName",
				"newName",
				"oldDestination",
				"newDestination",
				"oldYear", 
				"newYear", 
				"oldMonth",
				"newMonth",
				"oldFlow",
				"newFlow",
				"oldAchievement", 
				"newAchievement",
				"oldShipping",
				"newShipping",
				"oldAdjustment", 
				"newAdjustment", 
				"oldRemaining", 
				"newRemaining");
	}
}
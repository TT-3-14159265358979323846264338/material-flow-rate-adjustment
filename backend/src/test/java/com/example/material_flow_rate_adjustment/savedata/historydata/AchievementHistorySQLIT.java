package com.example.material_flow_rate_adjustment.savedata.historydata;

import java.util.List;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistorySQLIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAchievementHistory;

@SpringBootTest
@ActiveProfiles("test")
class AchievementHistorySQLIT extends BaseHistorySQLIT<AchievementHistoryRepository, AchievementHistorySQL>{
	@Autowired
	private AchievementHistoryRepository achievementHistoryRepository;
	
	@Autowired
	private EntityManager entityManager;

	@Override
	protected AchievementHistoryRepository repository() {
		return achievementHistoryRepository;
	}

	@Override
	protected AchievementHistorySQL entity() {
		return DefaultAchievementHistory.DUMMY_0.getSQL();
	}

	@Override
	protected EntityManager entityManager() {
		return entityManager;
	}

	@Override
	protected List<String> grantBigDecimalParams() {
		return List.of(
				"oldFlow",
				"newFlow");
	}

	@Override
	protected List<String> grantLengthVariableNameInHistory() {
		return List.of(
				"oldUserName",
				"newUserName",
				"oldName",
				"newName",
				"oldDestination",
				"newDestination",
				"oldLot",
				"newLot",
				"oldInspection",
				"newInspection");
	}

	@Override
	protected List<String> grantNotNullVariableNameInHistory() {
		return null;
	}

	@Override
	protected List<String> grantNotUpdateVariableNameInHistory() {
		return List.of(
				"oldUserName",
				"newUserName",
				"oldPlanId",
				"newPlanId",
				"oldYear",
				"newYear",
				"oldMonth",
				"newMonth",
				"newMonth",
				"oldMaterialId",
				"newMaterialId",
				"oldName",
				"newName",
				"oldDestination",
				"newDestination",
				"oldDate",
				"newDate",
				"oldLot",
				"newLot",
				"oldFlow",
				"newFlow",
				"oldInspection",
				"newInspection");
	}
}
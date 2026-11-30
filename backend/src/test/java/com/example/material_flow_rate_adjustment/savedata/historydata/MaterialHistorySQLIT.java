package com.example.material_flow_rate_adjustment.savedata.historydata;

import java.util.List;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistorySQLIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterialHistory;

@SpringBootTest
@ActiveProfiles("test")
class MaterialHistorySQLIT extends BaseHistorySQLIT<MaterialHistoryRepository, MaterialHistorySQL>{
	@Autowired
	private MaterialHistoryRepository materialHistoryRepository;
	
	@Autowired
	private EntityManager entityManager;

	@Override
	protected MaterialHistoryRepository repository() {
		return materialHistoryRepository;
	}

	@Override
	protected MaterialHistorySQL entity() {
		return DefaultMaterialHistory.DUMMY_0.getSQL();
	}

	@Override
	protected EntityManager entityManager() {
		return entityManager;
	}

	@Override
	protected List<String> grantBigDecimalParams() {
		return List.of(
				"oldBase",
				"newBase");
	}

	@Override
	protected List<String> grantLengthVariableNameInHistory() {
		return List.of(
				"oldName",
				"newName",
				"oldDestination",
				"newDestination",
				"oldUnit",
				"newUnit");
	}

	@Override
	protected List<String> grantNotNullVariableNameInHistory() {
		return null;
	}

	@Override
	protected List<String> grantNotUpdateVariableNameInHistory() {
		return List.of(
				"oldName",
				"newName",
				"oldDestination",
				"newDestination",
				"oldBase",
				"newBase",
				"oldUnit",
				"newUnit");
	}
}
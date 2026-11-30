package com.example.material_flow_rate_adjustment.savedata.historydata;

import java.util.List;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistorySQLIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultCalendarHistory;

@SpringBootTest
@ActiveProfiles("test")
class CalendarHistorySQLIT extends BaseHistorySQLIT<CalendarHistoryRepository, CalendarHistorySQL>{
	@Autowired
	private CalendarHistoryRepository calendarHistoryRepository;
	
	@Autowired
	private EntityManager entityManager;

	@Override
	protected CalendarHistoryRepository repository() {
		return calendarHistoryRepository;
	}

	@Override
	protected CalendarHistorySQL entity() {
		return DefaultCalendarHistory.DUMMY_0.getSQL();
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
				"oldName",
				"newName",
				"oldDestination",
				"newDestination",
				"oldType",
				"newType");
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
				"oldHoliday",
				"newHoliday",
				"oldType",
				"newType");
	}
}
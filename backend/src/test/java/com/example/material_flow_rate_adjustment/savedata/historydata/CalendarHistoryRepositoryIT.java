package com.example.material_flow_rate_adjustment.savedata.historydata;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistoryRepositoryIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultCalendarHistory;

@SpringBootTest
@ActiveProfiles("test")
class CalendarHistoryRepositoryIT extends BaseHistoryRepositoryIT<CalendarHistoryRepository, CalendarHistorySQL, DefaultCalendarHistory>{
	@Autowired
	private CalendarHistoryRepository calendarHistoryRepository;
	
	@Autowired
	private EntityManager entityManager;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	@Override
	protected CalendarHistoryRepository repository() {
		return calendarHistoryRepository;
	}
	
	@Override
	protected DefaultCalendarHistory[] targetEnum() {
		return DefaultCalendarHistory.values();
	}

	@Override
	protected EntityManager entityManager() {
		return entityManager;
	}

	@Override
	protected JdbcTemplate jdbcTemplate() {
		return jdbcTemplate;
	}
}
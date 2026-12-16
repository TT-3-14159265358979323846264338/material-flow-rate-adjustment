package com.example.material_flow_rate_adjustment.savedata.historydata;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistoryRepositoryIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultCalendarHistory;

@SpringBootTest
@ActiveProfiles("test")
class CalendarHistoryRepositoryIT extends BaseHistoryRepositoryIT<CalendarHistoryRepository, CalendarHistorySQL, DefaultCalendarHistory>{
	@Autowired
	private CalendarHistoryRepository calendarHistoryRepository;
	
	@Override
	protected CalendarHistoryRepository repository() {
		return calendarHistoryRepository;
	}
	
	@Override
	protected DefaultCalendarHistory[] targetEnum() {
		return DefaultCalendarHistory.values();
	}
}
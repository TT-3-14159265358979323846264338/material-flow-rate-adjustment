package com.example.material_flow_rate_adjustment.authpage.commonpage.getcalendar;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.commontest.BaseControllerIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.BaseSQLJoinColumn;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultCalendar;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterial;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.CalendarRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.CalendarSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class GetCalendarControllerIT extends BaseControllerIT{
	@Autowired
	private MaterialRepository materialRepository;
	
	@Autowired
	private CalendarRepository calendarRepository;
	
	private int materialId;
	private List<LocalDate> calendarDate;
	
	@Override
	@BeforeEach
	protected void setUp() {
		super.setUp();
		MaterialSQL material = materialRepository.save(DefaultMaterial.DUMMY_0.getSQL());
		List<CalendarSQL> calendars = calendarRepository.saveAll(BaseSQLJoinColumn.getSQLList(material, DefaultCalendar.values()))
														.stream()
														.filter(i -> !i.getHasDeleted())
														.toList();
		clear();
		materialId = material.getId();
		calendarDate = calendars.stream().map(CalendarSQL::getHoliday).toList();
	}
	
	@Test
	@Transactional
	void getSortCalendar() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		mockMvc.perform(get("/api/calendar")
				.param("year", String.valueOf(DefaultCalendar.MONTH.getYear()))
				.param("month", String.valueOf(DefaultCalendar.MONTH.getMonthValue()))
				.param("material", String.valueOf(materialId)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(8))
			.andExpect(jsonPath("$[0].holiday").value(calendarDate.getFirst().toString()))
			.andExpect(jsonPath("$[-1].holiday").value((calendarDate.get(3).toString())));
	}
	
	@Test
	@Transactional
	void validBody() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		assertValid(get("/api/material")
				.param("year", "0")
				.param("month", "0")
				.param("material", "0"));
	}
}
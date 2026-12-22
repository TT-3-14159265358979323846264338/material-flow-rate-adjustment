package com.example.material_flow_rate_adjustment.authpage.commonpage.correctcalendar;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.time.LocalDate;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.commontest.BaseCorrectControllerIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultCalendar;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterial;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.CalendarRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.CalendarSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.HolidayType;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class CorrectCalendarControllerIT extends BaseCorrectControllerIT{
	private static final LocalDate DUMMY_DATE = DefaultCalendar.DUMMY_0.getDate();
	private static final int DUMMY_YEAR = DefaultCalendar.MONTH.getYear();
	private static final int DUMMY_MONTH = DefaultCalendar.MONTH.getMonthValue();
	
	@Autowired
	private MaterialRepository materialRepository;
	
	@Autowired
	private CalendarRepository calendarRepository;
	
	private MaterialSQL material;
	
	@Override
	@BeforeEach
	protected void setUp() {
		super.setUp();
		material = materialRepository.save(DefaultMaterial.DUMMY_0.getSQL());
		clear();
	}
	
	@Test
	@Transactional
	void newCalendar() throws Exception {
		setAuthentication(accountIds.get(1), AccountRole.USER);
		mockMvcPerform(post("/api/calendar")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body(DUMMY_DATE, HolidayType.MORNING, DUMMY_YEAR, DUMMY_MONTH, material.getId())));
		assertSQL(calendarRepository, expectedNewCalendar());
	}
	
	CalendarSQL expectedNewCalendar() {
		return CalendarSQL.builder()
				.material(material)
				.holiday(DUMMY_DATE)
				.type(HolidayType.MORNING)
				.hasDeleted(false)
				.build();
	}
	
	@ParameterizedTest
	@MethodSource("correctSource")
	@Transactional
	void correctCalendar(HolidayType type, BiFunction<Integer, MaterialSQL, CalendarSQL> calendarFunction) throws Exception {
		CalendarSQL calendar = calendarRepository.save(DefaultCalendar.DUMMY_0.getSQL(material));
		clear();
		setAuthentication(accountIds.get(1), AccountRole.USER);
		mockMvcPerform(post("/api/calendar")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body(DUMMY_DATE, type, DUMMY_YEAR, DUMMY_MONTH, material.getId())));
		assertSQL(calendarRepository, calendar.getId(), calendarFunction.apply(calendar.getId(), material));
	}
	
	static Stream<Arguments> correctSource(){
		BiFunction<Integer, MaterialSQL, CalendarSQL> expectedChange = CorrectCalendarControllerIT::expectedChange;
		BiFunction<Integer, MaterialSQL, CalendarSQL> expectedDelete = CorrectCalendarControllerIT::expectedDelete;
		return Stream.of(Arguments.of(HolidayType.MORNING, expectedChange), Arguments.of(HolidayType.WORKING, expectedDelete));
	}
	
	static CalendarSQL expectedChange(int id, MaterialSQL material) {
		return CalendarSQL.builder()
				.id(id)
				.material(material)
				.holiday(DUMMY_DATE)
				.type(HolidayType.MORNING)
				.hasDeleted(false)
				.build();
	}
	
	static CalendarSQL expectedDelete(int id, MaterialSQL material) {
		return CalendarSQL.builder()
				.id(id)
				.material(material)
				.holiday(DUMMY_DATE)
				.type(HolidayType.ALL_DAY)
				.hasDeleted(true)
				.build();
	}
	
	@Test
	@Transactional
	void accessRestrictions() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		assertAccessRestrictions(post("/api/calendar")
											.contentType(MediaType.APPLICATION_JSON)
											.content(body(DUMMY_DATE, HolidayType.ALL_DAY, DUMMY_YEAR, DUMMY_MONTH, material.getId())));
	}
	
	@Test
	@Transactional
	void validBody() throws Exception {
		setAuthentication(accountIds.get(1), AccountRole.USER);
		assertValid(post("/api/calendar")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body(null, HolidayType.ALL_DAY, null, null, null)));
	}
	
	String body(LocalDate holiday, HolidayType type, Integer year, Integer month, Integer material) {
		return """
				{
					"calendars": [
						{
							"holiday": "%s",
							"code": "%s"
						}
					],
					"year": %d,
					"month": %d,
					"material": %d
				}
				""".formatted(holiday, type.name(), year, month, material);
	}
}
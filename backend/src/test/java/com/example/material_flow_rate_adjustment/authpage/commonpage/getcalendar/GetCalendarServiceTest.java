package com.example.material_flow_rate_adjustment.authpage.commonpage.getcalendar;

import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import com.example.material_flow_rate_adjustment.authpage.TransformService;
import com.example.material_flow_rate_adjustment.authpage.commonpage.getcalendar.GetCalendarService.Holidays;
import com.example.material_flow_rate_adjustment.commontest.BaseGetServiceTest;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultCalendar;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterial;
import com.example.material_flow_rate_adjustment.savedata.maindata.CalendarRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.CalendarSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;

@ExtendWith(MockitoExtension.class)
class GetCalendarServiceTest extends BaseGetServiceTest{
	@Mock
	private CalendarRepository calendarRepository;
	
	@Mock
	private TransformService transform;
	
	@InjectMocks
	private GetCalendarService getCalendarService;
	
	private MaterialSQL material;
	private List<CalendarSQL> calendars;
	
	@Captor
	private ArgumentCaptor<LocalDate> minDateCaptor;
	
	@Captor
	private ArgumentCaptor<LocalDate> maxDateCaptor;
	
	@Captor
	private ArgumentCaptor<Integer> idCaptor;
	
	@BeforeEach
	void setUp() {
		material = addId(DefaultMaterial.DUMMY_0.getSQL(), 0);
		calendars = addId(DefaultCalendar.DUMMY_0.getSQL(material), DefaultCalendar.DUMMY_1.getSQL(material));
	}
	
	@Test
	void getSortMaterial() {
		doReturn(LocalDate.MIN).when(transform).minDate(anyInt(), anyInt());
		doReturn(LocalDate.MAX).when(transform).maxDate(anyInt(), anyInt());
		doReturn(calendars).when(calendarRepository).findByHolidayBetweenAndMaterial_IdAndHasDeletedFalse(minDateCaptor.capture(), maxDateCaptor.capture(), idCaptor.capture(), sortCaptor.capture());
		List<Holidays> result = getCalendarService.getCalendar(defaultGetCalendarRecord());
		assertRecord(result, expectedCalendars());
		assertCaptor(minDateCaptor, LocalDate.MIN);
		assertCaptor(maxDateCaptor, LocalDate.MAX);
		assertCaptor(idCaptor, material.getId());
		assertCaptor(expectedSort());
	}
	
	GetCalendarRecord defaultGetCalendarRecord() {
		return new GetCalendarRecord(2026, 11, material.getId());
	}
	
	Sort expectedSort() {
		return Sort.by(Sort.Direction.ASC, "holiday");
	}
	
	List<Holidays> expectedCalendars(){
		return calendars.stream().map(this::createHolidays).toList();
	}
	
	Holidays createHolidays(CalendarSQL calendar) {
		return new Holidays(
				calendar.getHoliday(),
				calendar.getType());
	}
}
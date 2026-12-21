package com.example.material_flow_rate_adjustment.authpage.commonpage.correctcalendar;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.material_flow_rate_adjustment.authpage.MaterialRepositoryService;
import com.example.material_flow_rate_adjustment.commontest.BaseListCorrectServiceTest;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterial;
import com.example.material_flow_rate_adjustment.savedata.historydata.BaseMaterialHistory;
import com.example.material_flow_rate_adjustment.savedata.historydata.CalendarHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.CalendarHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.historydata.HistoryEnum;
import com.example.material_flow_rate_adjustment.savedata.maindata.CalendarRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.CalendarSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.HolidayType;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CorrectCalendarServiceTest extends BaseListCorrectServiceTest<CalendarSQL, CalendarRepository, CalendarHistorySQL, CalendarHistoryRepository>{
	@Mock
	private CalendarRepository calendarRepository;
	
	@Mock
	private CalendarHistoryRepository calendarHistoryRepository;
	
	@Mock
	private MaterialRepositoryService materialRepositoryService;
	
	@InjectMocks
	private CorrectCalendarService correctCalendarService;
	
	@Captor
	private ArgumentCaptor<LocalDate> minDateCaptor;
	
	@Captor
	private ArgumentCaptor<LocalDate> maxDateCaptor;

	@Override
	protected CalendarRepository mainRepository() {
		return calendarRepository;
	}

	@Override
	protected CalendarHistoryRepository historyRepository() {
		return calendarHistoryRepository;
	}
	
	@ParameterizedTest
	@MethodSource("correctSource")
	void correctCalendar(CorrectCalendarRecord data, List<CalendarSQL> existingCalendars, List<CalendarSQL> expectedMain, List<CalendarHistorySQL> expectedHistory) {
		doReturn(defaultMaterial()).when(materialRepositoryService).getMaterialSQL(0);
		doReturn(existingCalendars).when(calendarRepository).findWithEntityGraphByHolidayBetweenAndMaterial(minDateCaptor.capture(), maxDateCaptor.capture(), any());
		String result = correctCalendarService.correctCalendar(data, DUMMY_LOGIN_ID);
		assertThat(minDateCaptor.getValue()).isEqualTo(minDate(data));
		assertThat(maxDateCaptor.getValue()).isEqualTo(maxDate(data));
		assertComment(result);
		assertCaptor(expectedMain, expectedHistory);
	}
	
	static Stream<Arguments> correctSource(){
		return Stream.of(
				Arguments.of(newCalendarRecord(), newCalendarExistingCalendars(), newCalendarExpectedMain(), newCalendarExpectedHistory()),
				Arguments.of(deleteRecord(), deleteExistingCalendars(), deleteExpectedMain(), deleteExpectedHistory()),
				Arguments.of(changeRecord(), changeExistingCalendars(), changeExpectedMain(), changeExpectedHistory()),
				Arguments.of(changeRecord(), changeExistingCalendars(), changeExpectedMain(), changeExpectedHistory()),
				Arguments.of(noChangeRecord(), noChangeExistingCalendars(), noChangeExpectedMain(), noChangeExpectedHistory()));
	}
	
	static CorrectCalendarRecord newCalendarRecord() {
		return new CorrectCalendarRecord(
				List.of(new CalendarRecord(LocalDate.of(2026, 12, 1), HolidayType.ALL_DAY), 
						new CalendarRecord(LocalDate.of(2026, 12, 2), HolidayType.AFTERNOON),
						new CalendarRecord(LocalDate.of(2026, 12, 3), HolidayType.MORNING),
						new CalendarRecord(LocalDate.of(2026, 12, 4), HolidayType.WORKING)), 
				2026, 12, 0);
	}
	
	static List<CalendarSQL> newCalendarExistingCalendars(){
		return List.of();
	}
	
	static List<CalendarSQL> newCalendarExpectedMain(){
		return List.of(createCalendarSQL(LocalDate.of(2026, 12, 1), HolidayType.ALL_DAY, false),
				createCalendarSQL(LocalDate.of(2026, 12, 2), HolidayType.AFTERNOON, false),
				createCalendarSQL(LocalDate.of(2026, 12, 3), HolidayType.MORNING, false));
	}
	
	static List<CalendarHistorySQL> newCalendarExpectedHistory(){
		return List.of(createCreateCalendarHistory(LocalDate.of(2026, 12, 1), HolidayType.ALL_DAY),
				createCreateCalendarHistory(LocalDate.of(2026, 12, 2), HolidayType.AFTERNOON),
				createCreateCalendarHistory(LocalDate.of(2026, 12, 3), HolidayType.MORNING));
	}
	
	static CorrectCalendarRecord deleteRecord() {
		return new CorrectCalendarRecord(
				List.of(new CalendarRecord(LocalDate.of(2026, 12, 11), HolidayType.WORKING),
						new CalendarRecord(LocalDate.of(2026, 12, 12), HolidayType.WORKING),
						new CalendarRecord(LocalDate.of(2026, 12, 13), HolidayType.WORKING)), 
				2026, 12, 0);
	}
	
	static List<CalendarSQL> deleteExistingCalendars(){
		return List.of(createCalendarSQL(LocalDate.of(2026, 12, 11), HolidayType.ALL_DAY, false),
				createCalendarSQL(LocalDate.of(2026, 12, 12), HolidayType.MORNING, false),
				createCalendarSQL(LocalDate.of(2026, 12, 13), HolidayType.AFTERNOON, false));
	}
	
	static List<CalendarSQL> deleteExpectedMain(){
		return List.of(createCalendarSQL(LocalDate.of(2026, 12, 11), HolidayType.ALL_DAY, true),
				createCalendarSQL(LocalDate.of(2026, 12, 12), HolidayType.MORNING, true),
				createCalendarSQL(LocalDate.of(2026, 12, 13), HolidayType.AFTERNOON, true));
	}
	
	static List<CalendarHistorySQL> deleteExpectedHistory(){
		return List.of(createChangeCalendarHistory(LocalDate.of(2026, 12, 11), HolidayType.ALL_DAY, null, false, true, HistoryEnum.DELETE),
				createChangeCalendarHistory(LocalDate.of(2026, 12, 12), HolidayType.MORNING, null, false, true, HistoryEnum.DELETE),
				createChangeCalendarHistory(LocalDate.of(2026, 12, 13), HolidayType.AFTERNOON, null, false, true, HistoryEnum.DELETE));
	}
	
	static CorrectCalendarRecord changeRecord() {
		return new CorrectCalendarRecord(
				List.of(new CalendarRecord(LocalDate.of(2026, 12, 21), HolidayType.ALL_DAY),
						new CalendarRecord(LocalDate.of(2026, 12, 22), HolidayType.ALL_DAY),
						new CalendarRecord(LocalDate.of(2026, 12, 23), HolidayType.ALL_DAY)), 
				2026, 12, 0);
	}
	
	static List<CalendarSQL> changeExistingCalendars(){
		return List.of(createCalendarSQL(LocalDate.of(2026, 12, 21), HolidayType.MORNING, false),
				createCalendarSQL(LocalDate.of(2026, 12, 22), HolidayType.AFTERNOON, true),
				createCalendarSQL(LocalDate.of(2026, 12, 23), HolidayType.ALL_DAY, true));
	}
	
	static List<CalendarSQL> changeExpectedMain(){
		return List.of(createCalendarSQL(LocalDate.of(2026, 12, 21), HolidayType.ALL_DAY, false),
				createCalendarSQL(LocalDate.of(2026, 12, 22), HolidayType.ALL_DAY, false),
				createCalendarSQL(LocalDate.of(2026, 12, 23), HolidayType.ALL_DAY, false));
	}
	
	static List<CalendarHistorySQL> changeExpectedHistory(){
		return List.of(createChangeCalendarHistory(LocalDate.of(2026, 12, 21), HolidayType.MORNING, HolidayType.ALL_DAY, false, null, HistoryEnum.CHANGE),
				createChangeCalendarHistory(LocalDate.of(2026, 12, 22), HolidayType.AFTERNOON, HolidayType.ALL_DAY, true, false, HistoryEnum.CHANGE),
				createChangeCalendarHistory(LocalDate.of(2026, 12, 23), HolidayType.ALL_DAY, null, true, false, HistoryEnum.CHANGE));
	}
	
	static CorrectCalendarRecord noChangeRecord() {
		return new CorrectCalendarRecord(
				List.of(new CalendarRecord(LocalDate.of(2026, 12, 30), HolidayType.WORKING),
						new CalendarRecord(LocalDate.of(2026, 12, 31), HolidayType.ALL_DAY)), 
				2026, 12, 0);
	}
	
	static List<CalendarSQL> noChangeExistingCalendars(){
		return List.of(createCalendarSQL(LocalDate.of(2026, 12, 30), HolidayType.ALL_DAY, true),
				createCalendarSQL(LocalDate.of(2026, 12, 31), HolidayType.ALL_DAY, false));
	}
	
	static List<CalendarSQL> noChangeExpectedMain(){
		return List.of();
	}
	
	static List<CalendarHistorySQL> noChangeExpectedHistory(){
		return List.of();
	}
	
	static CalendarSQL createCalendarSQL(LocalDate holiday, HolidayType type, boolean hasDeleted) {
		return  CalendarSQL.builder()
				.material(defaultMaterial())
				.holiday(holiday)
				.type(type)
				.hasDeleted(hasDeleted)
				.build();
	}
	
	static CalendarHistorySQL createCreateCalendarHistory(LocalDate holiday, HolidayType type) {
		return CalendarHistorySQL.builder()
				.baseMaterialHistory(BaseMaterialHistory.builder()
						.newMaterialId(DUMMY_ID)
						.newName(DefaultMaterial.DUMMY_0.getName())
						.newDestination(DefaultMaterial.DUMMY_0.getDestination())
						.build())
				.newHoliday(holiday)
				.newType(type.name())
				.hasDeletedNew(false)
				.action(HistoryEnum.CREATE.name())
				.actionId(ACCOUNT_ID)
				.actionUser(DUMMY_ACCOUNT.getDisplayedUser())
				.build();
	}
	
	static CalendarHistorySQL createChangeCalendarHistory(LocalDate holiday, HolidayType oldType, HolidayType newType, boolean hasDeletedOld, Boolean hasDeletedNew, HistoryEnum action) {
		return CalendarHistorySQL.builder()
				.baseMaterialHistory(BaseMaterialHistory.builder()
						.oldMaterialId(DUMMY_ID)
						.oldName(DefaultMaterial.DUMMY_0.getName())
						.oldDestination(DefaultMaterial.DUMMY_0.getDestination())
						.build())
				.oldHoliday(holiday)
				.oldType(oldType.name())
				.newType(newType == null? null: newType.name())
				.hasDeletedOld(hasDeletedOld)
				.hasDeletedNew(hasDeletedNew)
				.action(action.name())
				.actionId(ACCOUNT_ID)
				.actionUser(DUMMY_ACCOUNT.getDisplayedUser())
				.build();
	}
	
	static MaterialSQL defaultMaterial() {
		MaterialSQL material = DefaultMaterial.DUMMY_0.getSQL();
		ReflectionTestUtils.setField(material, "id", DUMMY_ID);
		return material;
	}
	
	LocalDate minDate(CorrectCalendarRecord data) {
		return YearMonth.of(data.year(), data.month()).atDay(1);
	}
	
	LocalDate maxDate(CorrectCalendarRecord data) {
		return YearMonth.of(data.year(), data.month()).atEndOfMonth();
	}
}
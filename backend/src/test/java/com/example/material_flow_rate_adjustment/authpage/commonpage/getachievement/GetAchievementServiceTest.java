package com.example.material_flow_rate_adjustment.authpage.commonpage.getachievement;

import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.example.material_flow_rate_adjustment.authpage.MonthPlanRepositoryService;
import com.example.material_flow_rate_adjustment.authpage.TransformService;
import com.example.material_flow_rate_adjustment.authpage.commonpage.getachievement.GetAchievementService.Achievement;
import com.example.material_flow_rate_adjustment.authpage.commonpage.getachievement.GetAchievementService.Schedule;
import com.example.material_flow_rate_adjustment.authpage.commonpage.getachievement.GetAchievementService.TotalAchievement;
import com.example.material_flow_rate_adjustment.commontest.BaseGetServiceTest;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAchievement;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterial;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultPlan;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.CalendarRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.CalendarSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.HolidayType;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanSQL;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GetAchievementServiceTest extends BaseGetServiceTest{
	@Mock
	private AchievementRepository achievementRepository;
	
	@Mock
	private CalendarRepository calendarRepository;
	
	@Mock
	private TransformService transform;
	
	@Mock
	private MonthPlanRepositoryService monthPlanRepositoryService;
	
	@Spy
	@InjectMocks
	private GetAchievementService getAchievementService;
	
	@ParameterizedTest
	@MethodSource("getSource")
	void getAchievement(YearMonth nowYearMonth, DefaultMaterial defaultMaterial, Function<YearMonth, List<Schedule>> expectedScheduleMethod, String expectedUnit) {
		YearMonth targetYearMonth = DefaultPlan.DUMMY_0.getYearMonth();
		MaterialSQL material = defaultMaterial.getSQL();
		MonthPlanSQL plan = DefaultPlan.DUMMY_0.getSQL(material);
		List<AchievementSQL> achievements = defaultAchievementSQL(plan);
		doReturn(nowYearMonth).when(getAchievementService).nowYearMonth();
		doReturn(nowYearMonth.atDay(25)).when(getAchievementService).nowLocalDate();
		doReturn(plan).when(monthPlanRepositoryService).getMonthPlanSQL(0);
		doReturn(achievements).when(achievementRepository).findByPlanAndHasDeletedFalse(plan);
		doReturn(defaultCalendarSQL(targetYearMonth)).when(calendarRepository).findByHolidayBetweenAndMaterialAndHasDeletedFalse(any(), any(), any());
		TotalAchievement result = getAchievementService.getAchievement(0);
		assertRecord(result, expectedRecord(achievements, expectedScheduleMethod.apply(targetYearMonth), expectedUnit));
	}
	
	static Stream<Arguments> getSource(){
		Function<YearMonth, List<Schedule>> expectedNoBaseScheduleMethod = GetAchievementServiceTest::expectedNoBaseSchedule;
		Function<YearMonth, List<Schedule>> expectedBaseScheduleMethod = GetAchievementServiceTest::expectedBaseSchedule;
		Function<YearMonth, List<Schedule>> expectedAnotherMonthScheduleMethod = GetAchievementServiceTest::expectedAnotherMonthSchedule;
		return Stream.of(
				Arguments.of(DefaultPlan.DUMMY_0.getYearMonth(), DefaultMaterial.DUMMY_0, expectedNoBaseScheduleMethod, DefaultMaterial.DUMMY_0.getUnit()),
				Arguments.of(DefaultPlan.DUMMY_0.getYearMonth(), DefaultMaterial.DUMMY_1, expectedBaseScheduleMethod, "Lot"),
				Arguments.of(DefaultPlan.DUMMY_1.getYearMonth(), DefaultMaterial.DUMMY_1, expectedAnotherMonthScheduleMethod, "Lot"));
	}
	
	static List<Schedule> expectedNoBaseSchedule(YearMonth month) {
		return List.of(new Schedule(month.atDay(25), BigDecimal.TWO),
				new Schedule(month.atDay(26), BigDecimal.ONE),
				new Schedule(month.atDay(27), BigDecimal.ONE),
				new Schedule(month.atDay(30), BigDecimal.TWO));
	}
	
	static List<Schedule> expectedBaseSchedule(YearMonth month) {
		return List.of(new Schedule(month.atDay(25), BigDecimal.ONE),
				new Schedule(month.atDay(26), BigDecimal.ONE),
				new Schedule(month.atDay(27), BigDecimal.ONE));
	}
	
	static List<Schedule> expectedAnotherMonthSchedule(YearMonth month){
		return List.of(new Schedule(month.atDay(1), BigDecimal.ONE),
				new Schedule(month.atDay(2), BigDecimal.ONE),
				new Schedule(month.atDay(3), BigDecimal.ONE));
	}
	
	List<AchievementSQL> defaultAchievementSQL(MonthPlanSQL plan){
		return addId(DefaultAchievement.DUMMY_0.getSQL(plan), 
				DefaultAchievement.DUMMY_1.getSQL(plan),
				DefaultAchievement.DUMMY_2.getSQL(plan),
				DefaultAchievement.DUMMY_3.getSQL(plan),
				DefaultAchievement.DUMMY_4.getSQL(plan),
				DefaultAchievement.DUMMY_5.getSQL(plan));
	}
	
	List<CalendarSQL> defaultCalendarSQL(YearMonth nowYearMonth){
		return List.of(CalendarSQL.builder().holiday(nowYearMonth.atDay(26)).type(HolidayType.MORNING).build(),
				CalendarSQL.builder().holiday(nowYearMonth.atDay(27)).type(HolidayType.AFTERNOON).build(),
				CalendarSQL.builder().holiday(nowYearMonth.atDay(28)).type(HolidayType.ALL_DAY).build(),
				CalendarSQL.builder().holiday(nowYearMonth.atDay(29)).type(HolidayType.ALL_DAY).build());
	}
	
	TotalAchievement expectedRecord(List<AchievementSQL> achievements, List<Schedule> expectedSchedule, String expectedUnit) {
		return new TotalAchievement(expectedPassed(), expectedUninspection(), expectedAchievement(achievements), expectedSchedule, expectedUnit);
	}
	
	BigDecimal expectedPassed() {
		return DefaultAchievement.DUMMY_0.getFlow().add(DefaultAchievement.DUMMY_1.getFlow());
	}
	
	BigDecimal expectedUninspection() {
		return DefaultAchievement.DUMMY_4.getFlow().add(DefaultAchievement.DUMMY_5.getFlow());
	}
	
	List<Achievement> expectedAchievement(List<AchievementSQL> achievements){
		return achievements.stream().map(this::createAchievement).toList();
	}
	
	Achievement createAchievement(AchievementSQL achievement) {
		return new Achievement(
				achievement.getId(),
				achievement.getUserName(),
				achievement.getDate(),
				achievement.getLot(),
				achievement.getFlow(),
				achievement.getInspection());
	}
}
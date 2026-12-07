package com.example.material_flow_rate_adjustment.authpage;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterial;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultPlan;
import com.example.material_flow_rate_adjustment.errorhandling.DataBaseException;
import com.example.material_flow_rate_adjustment.errorhandling.NotFindException;
import com.example.material_flow_rate_adjustment.errorhandling.SentenceException;
import com.example.material_flow_rate_adjustment.savedata.historydata.AchievementHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.historydata.BaseHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.historydata.BaseMaterialHistory;
import com.example.material_flow_rate_adjustment.savedata.historydata.HistoryEnum;
import com.example.material_flow_rate_adjustment.savedata.historydata.PlanHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.PlanHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.BaseSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.Inspection;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanSQL;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UtilityServiceTest {
	@Mock
	private AccountRepository accountRepository;
	
	@Mock
	private MaterialRepository materialRepository;
	
	@Mock
	private MonthPlanRepository monthPlanRepository;
	
	@Mock
	private PlanHistoryRepository planHistoryRepository;
	
	@Mock
	private AchievementRepository achievementRepository;
	
	@Spy
	@InjectMocks
	private UtilityService utilityService;
	
	@Mock
	private BaseSQL baseSQL;
	
	@Mock
	private BaseHistorySQL baseHistorySQL;
	
	@Test
	void findAccountStringId() {
		AccountSQL account = mock(AccountSQL.class);
		doReturn(Optional.ofNullable(account)).when(accountRepository).findById(0);
		AccountSQL result = utilityService.getAccountSQL("0");
		assertThat(result).isEqualTo(account);
	}
	
	@Test
	void notFindAccountStringId() {
		doReturn(Optional.empty()).when(accountRepository).findById(any());
		assertThatThrownBy(() -> utilityService.getAccountSQL("0")).isInstanceOf(NotFindException.class);
	}
	
	@Test
	void findAccountIntegerId() {
		AccountSQL account = mock(AccountSQL.class);
		doReturn(Optional.ofNullable(account)).when(accountRepository).findById(0);
		AccountSQL result = utilityService.getAccountSQL(0);
		assertThat(result).isEqualTo(account);
	}
	
	@Test
	void notFindAccountIntegerId() {
		doReturn(Optional.empty()).when(accountRepository).findById(any());
		assertThatThrownBy(() -> utilityService.getAccountSQL(0)).isInstanceOf(NotFindException.class);
	}
	
	@Test
	void findUniqueLoginUser() {
		doReturn(true).when(accountRepository).existsByLoginUserAndHasDeletedFalse(any());
		assertThatThrownBy(() -> utilityService.validLoginUser("dummy")).isInstanceOf(DataBaseException.class);
	}
	
	@Test
	void notFindUniqueLoginUser() {
		doReturn(false).when(accountRepository).existsByLoginUserAndHasDeletedFalse(any());
		assertThatCode(() -> utilityService.validLoginUser("dummy")).doesNotThrowAnyException();
	}
	
	@Test
	void findUniqueDisplayedUser() {
		doReturn(true).when(accountRepository).existsByDisplayedUserAndHasDeletedFalse(any());
		assertThatThrownBy(() -> utilityService.validDisplayedUser("dummy")).isInstanceOf(DataBaseException.class);
	}
	
	@Test
	void notFindUniqueDisplayedUser() {
		doReturn(false).when(accountRepository).existsByDisplayedUserAndHasDeletedFalse(any());
		assertThatCode(() -> utilityService.validDisplayedUser("dummy")).doesNotThrowAnyException();
	}
	
	@Test
	void findMaterial() {
		MaterialSQL material = mock(MaterialSQL.class);
		doReturn(Optional.ofNullable(material)).when(materialRepository).findById(any());
		MaterialSQL result = utilityService.getMaterialSQL(0);
		assertThat(result).isEqualTo(material);
	}
	
	@Test
	void notFindMaterial() {
		doReturn(Optional.empty()).when(materialRepository).findById(any());
		assertThatThrownBy(() -> utilityService.getMaterialSQL(0)).isInstanceOf(NotFindException.class);
	}
	
	@Test
	void findUniqueMaterial() {
		doReturn(true).when(materialRepository).existsByNameAndDestinationAndHasDeletedFalse(any(), any());
		assertThatThrownBy(() -> utilityService.validMaterial("dummy", "dummy")).isInstanceOf(DataBaseException.class);
	}
	
	@Test
	void notFindUniqueMaterial() {
		doReturn(false).when(materialRepository).existsByNameAndDestinationAndHasDeletedFalse(any(), any());
		assertThatCode(() -> utilityService.validMaterial("dummy", "dummy")).doesNotThrowAnyException();
	}
	
	@Test
	void findPlan() {
		MonthPlanSQL plan = mock(MonthPlanSQL.class);
		doReturn(Optional.ofNullable(plan)).when(monthPlanRepository).findWithEntityGraphById(anyInt());
		MonthPlanSQL result = utilityService.getMonthPlanSQL(0);
		assertThat(result).isEqualTo(plan);
	}
	
	@Test
	void notFindPlan() {
		doReturn(Optional.empty()).when(monthPlanRepository).findWithEntityGraphById(anyInt());
		assertThatThrownBy(() -> utilityService.getMonthPlanSQL(0)).isInstanceOf(NotFindException.class);
	}
	
	@Test
	void findUniquePlan() {
		doReturn(true).when(monthPlanRepository).existsByMaterial_IdAndYearAndMonthAndHasDeletedFalse(anyInt(), anyInt(), anyInt());
		assertThatThrownBy(() -> utilityService.validPlan(0, 0, 0)).isInstanceOf(DataBaseException.class);
	}
	
	@Test
	void notFindUniquePlan() {
		doReturn(false).when(monthPlanRepository).existsByMaterial_IdAndYearAndMonthAndHasDeletedFalse(anyInt(), anyInt(), anyInt());
		assertThatCode(() -> utilityService.validPlan(0, 0, 0)).doesNotThrowAnyException();
	}
	
	@Test
	void findAchievement() {
		AchievementSQL achievement = mock(AchievementSQL.class);
		doReturn(Optional.ofNullable(achievement)).when(achievementRepository).findWithEntityGraphById(anyInt());
		AchievementSQL result = utilityService.getAchievementSQL(0);
		assertThat(result).isEqualTo(achievement);
	}
	
	@Test
	void notFindAchievement() {
		doReturn(Optional.empty()).when(achievementRepository).findWithEntityGraphById(anyInt());
		assertThatThrownBy(() -> utilityService.getAchievementSQL(0)).isInstanceOf(NotFindException.class);
	}
	
	@Test
	void findUniqueAchievement() {
		doReturn(true).when(achievementRepository).existsByLotAndDateBetweenAndHasDeletedFalse(any(), any(), any());
		assertThatThrownBy(() -> utilityService.validAchievement("dummy", LocalDate.now())).isInstanceOf(DataBaseException.class);
	}
	
	@Test
	void notFindUniqueAchievement() {
		doReturn(false).when(achievementRepository).existsByLotAndDateBetweenAndHasDeletedFalse(any(), any(), any());
		assertThatCode(() -> utilityService.validAchievement("dummy", LocalDate.now())).doesNotThrowAnyException();
	}
	
	@ParameterizedTest
	@CsvSource({"base, target, false", "base, base, true", "base, , true", "base, '', true"})
	void existsStringChange(String base, String target, boolean expected) {
		boolean result = utilityService.isNotChanged(base, target);
		assertThat(result).isEqualTo(expected);
	}
	
	@ParameterizedTest
	@CsvSource({"1, 0, false", "1, 1, true", "1, , true"})
	void existsObjectChange(Integer base, Integer target, boolean expected) {
		boolean result = utilityService.isNotChanged(base, target);
		assertThat(result).isEqualTo(expected);
	}
	
	@Test
	void setTarget() {
		doReturn(0).when(baseSQL).getId();
		doNothing().when(baseHistorySQL).setTargetId(0);
		utilityService.setTargetId(baseSQL, baseHistorySQL);
		verify(baseHistorySQL).setTargetId(0);
	}
	
	@ParameterizedTest
	@CsvSource({"1, 1", ", 0"})
	void runMethod(Integer id, int expected) {
		doReturn(id).when(baseHistorySQL).getTargetId();
		Runnable method = mock(Runnable.class);
		utilityService.notNullMethod(baseHistorySQL, method);
		verify(method, times(expected)).run();
	}
	
	@Test
	void changeData() {
		HandleData handle = createHandleData();
		doReturn(1).when(baseHistorySQL).getTargetId();
		utilityService.changeData(handle.account, baseSQL, handle.mainRepository, baseHistorySQL, handle.historyRepository);
		assertHandle(handle, HistoryEnum.CHANGE);
	}
	
	@Test
	void notChangeData() {
		doReturn(null).when(baseHistorySQL).getTargetId();
		assertThatThrownBy(() -> 
			utilityService.changeData(null, null, null, baseHistorySQL, null)
		).isInstanceOf(SentenceException.class);
	}
	
	@Test
	void deleteData() {
		HandleData handle = createHandleData();
		ArgumentCaptor<Boolean> deleteCaptor = ArgumentCaptor.forClass(Boolean.class);
		doNothing().when(baseSQL).setHasDeleted(deleteCaptor.capture());
		doNothing().when(baseHistorySQL).setHasDeletedNew(deleteCaptor.capture());
		ArgumentCaptor<Integer> idCaptor = ArgumentCaptor.forClass(Integer.class);
		doNothing().when(baseHistorySQL).setTargetId(idCaptor.capture());
		doReturn(10).when(baseSQL).getId();
		utilityService.deleteData(handle.account, baseSQL, handle.mainRepository, baseHistorySQL, handle.historyRepository);
		assertThat(deleteCaptor.getAllValues())
			.hasSize(2)
			.containsOnly(true);
		assertThat(idCaptor.getValue()).isEqualTo(10);
		assertHandle(handle, HistoryEnum.DELETE);
	}
	
	record HandleData(AccountSQL account, 
			JpaRepository<BaseSQL, Integer> mainRepository, 
			JpaRepository<BaseHistorySQL, Integer> historyRepository,
			ArgumentCaptor<String> actionNameCaptor, 
			ArgumentCaptor<Integer> actionIdCaptor,
			ArgumentCaptor<String> actionUserCaptor) {}
	
	HandleData createHandleData() {
		AccountSQL account = AccountSQL.builder().id(1).displayedUser("dummy").build();
		@SuppressWarnings("unchecked")
		JpaRepository<BaseSQL, Integer> mainRepository = mock(JpaRepository.class);
		@SuppressWarnings("unchecked")
		JpaRepository<BaseHistorySQL, Integer> historyRepository = mock(JpaRepository.class);
		ArgumentCaptor<String> actionNameCaptor = ArgumentCaptor.forClass(String.class);
		doNothing().when(baseHistorySQL).setAction(actionNameCaptor.capture());
		ArgumentCaptor<Integer> actionIdCaptor = ArgumentCaptor.forClass(Integer.class);
		doNothing().when(baseHistorySQL).setActionId(actionIdCaptor.capture());
		ArgumentCaptor<String> actionUserCaptor = ArgumentCaptor.forClass(String.class);
		doNothing().when(baseHistorySQL).setActionUser(actionUserCaptor.capture());
		return new HandleData(account, mainRepository, historyRepository, actionNameCaptor, actionIdCaptor, actionUserCaptor);
	}
	
	void assertHandle(HandleData handle, HistoryEnum historyEnum) {
		verify(handle.mainRepository).save(any());
		assertThat(handle.actionNameCaptor.getValue()).isEqualTo(historyEnum.name());
		assertThat(handle.actionIdCaptor.getValue()).isEqualTo(handle.account.getId());
		assertThat(handle.actionUserCaptor.getValue()).isEqualTo(handle.account.getDisplayedUser());
		verify(handle.historyRepository).save(any());
	}
	
	@ParameterizedTest
	@MethodSource("notCorrectSource")
	void cannotCorrectPlanAchievement(MonthPlanSQL plan, AchievementHistorySQL achievementHistory, List<AchievementSQL> achievements) {
		doReturn(achievements).when(achievementRepository).findByPlanAndInspectionAndHasDeletedFalse(plan, Inspection.PASSED);
		utilityService.correctPlanAchievement(plan, achievementHistory, null);
		verify(utilityService, never()).correctPlan(any(), any(), any());
	}
	
	static Stream<Arguments> notCorrectSource(){
		return Stream.of(
				//未検査であった時　(便宜上、総実績が異なるデータにしている)
				Arguments.of(MonthPlanSQL.builder().achievement(new BigDecimal("20")).build(), 
						AchievementHistorySQL.builder().newInspection(null).oldInspection(Inspection.UNINSPECTION.name()).newFlow(null).build(), 
						List.of(AchievementSQL.builder().flow(new BigDecimal("10")).build())),
				Arguments.of(MonthPlanSQL.builder().achievement(new BigDecimal("20")).build(), 
						AchievementHistorySQL.builder().newInspection(null).oldInspection(Inspection.UNINSPECTION.name()).newFlow(new BigDecimal("10")).build(), 
						List.of(AchievementSQL.builder().flow(new BigDecimal("10")).build())),
				//不合格であった時　(便宜上、総実績が異なるデータにしている)
				Arguments.of(MonthPlanSQL.builder().achievement(new BigDecimal("20")).build(), 
						AchievementHistorySQL.builder().newInspection(null).oldInspection(Inspection.FAILED.name()).newFlow(null).build(), 
						List.of(AchievementSQL.builder().flow(new BigDecimal("10")).build())),
				Arguments.of(MonthPlanSQL.builder().achievement(new BigDecimal("20")).build(), 
						AchievementHistorySQL.builder().newInspection(null).oldInspection(Inspection.FAILED.name()).newFlow(new BigDecimal("10")).build(), 
						List.of(AchievementSQL.builder().flow(new BigDecimal("10")).build())),
				//未検査を不合格にする時　(便宜上、総実績が異なるデータにしている)
				Arguments.of(MonthPlanSQL.builder().achievement(new BigDecimal("20")).build(), 
						AchievementHistorySQL.builder().newInspection(Inspection.UNINSPECTION.name()).oldInspection(Inspection.FAILED.name()).newFlow(null).build(), 
						List.of(AchievementSQL.builder().flow(new BigDecimal("10")).build())),
				Arguments.of(MonthPlanSQL.builder().achievement(new BigDecimal("20")).build(), 
						AchievementHistorySQL.builder().newInspection(Inspection.UNINSPECTION.name()).oldInspection(Inspection.FAILED.name()).newFlow(new BigDecimal("10")).build(), 
						List.of(AchievementSQL.builder().flow(new BigDecimal("10")).build())),
				//不合格を未検査にする時　(便宜上、総実績が異なるデータにしている)
				Arguments.of(MonthPlanSQL.builder().achievement(new BigDecimal("20")).build(), 
						AchievementHistorySQL.builder().newInspection(Inspection.FAILED.name()).oldInspection(Inspection.UNINSPECTION.name()).newFlow(null).build(), 
						List.of(AchievementSQL.builder().flow(new BigDecimal("10")).build())),
				Arguments.of(MonthPlanSQL.builder().achievement(new BigDecimal("20")).build(), 
						AchievementHistorySQL.builder().newInspection(Inspection.FAILED.name()).oldInspection(Inspection.UNINSPECTION.name()).newFlow(new BigDecimal("10")).build(), 
						List.of(AchievementSQL.builder().flow(new BigDecimal("10")).build())),
				//総実績に関わらない操作をして、総実績が変わらない時　(便宜上、合格品の数量変更データにしている)
				Arguments.of(MonthPlanSQL.builder().achievement(new BigDecimal("20")).build(), 
						AchievementHistorySQL.builder().newInspection(null).oldInspection(Inspection.PASSED.name()).newFlow(new BigDecimal("10")).build(), 
						List.of(AchievementSQL.builder().flow(new BigDecimal("10")).build(), 
								AchievementSQL.builder().flow(new BigDecimal("5.5")).build(),
								AchievementSQL.builder().flow(new BigDecimal("4.5")).build())));
	}
	
	@ParameterizedTest
	@MethodSource("correctSource")
	void canCorrectPlanAchievement(AchievementHistorySQL achievementHistory) {
		MonthPlanSQL plan = MonthPlanSQL.builder().achievement(new BigDecimal("20")).build();
		List<AchievementSQL> achievements = List.of(AchievementSQL.builder().flow(new BigDecimal("10")).build());
		doReturn(achievements).when(achievementRepository).findByPlanAndInspectionAndHasDeletedFalse(plan, Inspection.PASSED);
		doNothing().when(utilityService).correctPlan(any(), any(), any());
		utilityService.correctPlanAchievement(plan, achievementHistory, null);
		verify(utilityService).correctPlan(any(), any(), any());
	}
	
	static Stream<Arguments> correctSource(){
		return Stream.of(
				//合格した時
				Arguments.of(AchievementHistorySQL.builder().newInspection(Inspection.PASSED.name()).oldInspection(null).newFlow(null).build()), 
				Arguments.of(AchievementHistorySQL.builder().newInspection(Inspection.PASSED.name()).oldInspection(null).newFlow(new BigDecimal("10")).build()), 
				//不合格が合格した時
				Arguments.of(AchievementHistorySQL.builder().newInspection(Inspection.PASSED.name()).oldInspection(Inspection.FAILED.name()).newFlow(null).build()), 
				Arguments.of(AchievementHistorySQL.builder().newInspection(Inspection.PASSED.name()).oldInspection(Inspection.FAILED.name()).newFlow(new BigDecimal("10")).build()), 
				//未検査が合格した時
				Arguments.of(AchievementHistorySQL.builder().newInspection(Inspection.PASSED.name()).oldInspection(Inspection.UNINSPECTION.name()).newFlow(null).build()), 
				Arguments.of(AchievementHistorySQL.builder().newInspection(Inspection.PASSED.name()).oldInspection(Inspection.UNINSPECTION.name()).newFlow(new BigDecimal("10")).build()), 
				//合格が不合格になる時
				Arguments.of(AchievementHistorySQL.builder().newInspection(Inspection.FAILED.name()).oldInspection(Inspection.PASSED.name()).newFlow(null).build()), 
				Arguments.of(AchievementHistorySQL.builder().newInspection(Inspection.FAILED.name()).oldInspection(Inspection.PASSED.name()).newFlow(new BigDecimal("10")).build()), 
				//合格が未検査になる時
				Arguments.of(AchievementHistorySQL.builder().newInspection(Inspection.UNINSPECTION.name()).oldInspection(Inspection.PASSED.name()).newFlow(null).build()), 
				Arguments.of(AchievementHistorySQL.builder().newInspection(Inspection.UNINSPECTION.name()).oldInspection(Inspection.PASSED.name()).newFlow(new BigDecimal("10")).build()),
				//既に合格している数量を変更する時
				Arguments.of(AchievementHistorySQL.builder().newInspection(null).oldInspection(Inspection.PASSED.name()).newFlow(new BigDecimal("10")).build()));
	}
	
	@Test
	void correctPlan() {
		ArgumentCaptor<MonthPlanSQL> planSaveCaptor = ArgumentCaptor.forClass(MonthPlanSQL.class);
		doReturn(null).when(monthPlanRepository).save(planSaveCaptor.capture());
		ArgumentCaptor<PlanHistorySQL> planHistorySaveCaptor = ArgumentCaptor.forClass(PlanHistorySQL.class);
		doReturn(null).when(planHistoryRepository).save(planHistorySaveCaptor.capture());
		utilityService.correctPlan(defaultPlan(), defaultBigDecimal(), defaultAccount());
		assertThat(planSaveCaptor.getValue())
			.usingRecursiveComparison()
			.ignoringFields("id", "updatedDate", "createdDate")
			.withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
			.isEqualTo(expectedPlan());
		assertThat(planHistorySaveCaptor.getValue())
			.usingRecursiveComparison()
			.ignoringFields("id", "createdDate")
			.withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
			.isEqualTo(expectedHistory());
	}
	
	MonthPlanSQL defaultPlan() {
		MaterialSQL material = DefaultMaterial.DUMMY_0.getSQL();
		ReflectionTestUtils.setField(material, "id", 10);
		MonthPlanSQL plan =  DefaultPlan.DUMMY_0.getSQL(material);
		ReflectionTestUtils.setField(plan, "id", 11);
		return plan;
	}
	
	BigDecimal defaultBigDecimal() {
		return new BigDecimal("20.05");
	}
	
	AccountSQL defaultAccount() {
		AccountSQL account = DefaultAccount.DUMMY_0.getSQL();
		ReflectionTestUtils.setField(account, "id", 12);
		return account;
	}
	
	MonthPlanSQL expectedPlan() {
		MonthPlanSQL plan = defaultPlan();
		plan.setAchievement(defaultBigDecimal());
		return plan;
	}
	
	PlanHistorySQL expectedHistory() {
		AccountSQL account = defaultAccount();
		MonthPlanSQL plan = defaultPlan();
		return PlanHistorySQL.builder()
				.targetId(plan.getId())
				.baseMaterialHistory(BaseMaterialHistory.builder()
						.oldMaterialId(plan.getMaterial().getId())
						.oldName(plan.getMaterial().getName())
						.oldDestination(plan.getMaterial().getDestination())
						.build())
				.oldYear(plan.getYear())
				.oldMonth(plan.getMonth())
				.oldFlow(plan.getFlow())
				.oldAchievement(plan.getAchievement())
				.newAchievement(defaultBigDecimal())
				.oldShipping(plan.getShipping())
				.oldAdjustment(plan.getAdjustment())
				.oldRemaining(plan.getRemaining())
				.hasDeletedOld(plan.getHasDeleted())
				.action(HistoryEnum.CHANGE.name())
				.actionId(account.getId())
				.actionUser(account.getDisplayedUser())
				.build();
	}
}
package com.example.material_flow_rate_adjustment.authpage;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterial;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultPlan;
import com.example.material_flow_rate_adjustment.savedata.historydata.AchievementHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.historydata.BaseMaterialHistory;
import com.example.material_flow_rate_adjustment.savedata.historydata.HistoryEnum;
import com.example.material_flow_rate_adjustment.savedata.historydata.PlanHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.PlanHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.Inspection;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanSQL;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CorrectPlanAchievementServiceTest {
	@Spy
	private ChangeDataService changeDataService;
	
	@Mock
	private MonthPlanRepository monthPlanRepository;
	
	@Mock
	private PlanHistoryRepository planHistoryRepository;
	
	@Mock
	private AchievementRepository achievementRepository;
	
	@Spy
	@InjectMocks
	private CorrectPlanAchievementService correctPlanAchievementService;
	
	@ParameterizedTest
	@MethodSource("notCorrectSource")
	void cannotCorrectPlanAchievement(MonthPlanSQL plan, AchievementHistorySQL achievementHistory, List<AchievementSQL> achievements) {
		doReturn(achievements).when(achievementRepository).findByPlanAndInspectionAndHasDeletedFalse(plan, Inspection.PASSED);
		correctPlanAchievementService.correctPlanAchievement(plan, achievementHistory, null);
		verify(correctPlanAchievementService, never()).correctPlan(any(), any(), any());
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
		doNothing().when(correctPlanAchievementService).correctPlan(any(), any(), any());
		correctPlanAchievementService.correctPlanAchievement(plan, achievementHistory, null);
		verify(correctPlanAchievementService).correctPlan(any(), any(), any());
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
		correctPlanAchievementService.correctPlan(defaultPlan(), defaultBigDecimal(), defaultAccount());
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
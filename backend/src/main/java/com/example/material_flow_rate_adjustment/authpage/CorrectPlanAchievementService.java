package com.example.material_flow_rate_adjustment.authpage;

import java.math.BigDecimal;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.example.material_flow_rate_adjustment.savedata.historydata.AchievementHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.historydata.BaseMaterialHistory;
import com.example.material_flow_rate_adjustment.savedata.historydata.PlanHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.PlanHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.Inspection;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanSQL;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CorrectPlanAchievementService {
	private final ChangeDataService changeDataService;
	private final MonthPlanRepository monthPlanRepository;
	private final PlanHistoryRepository planHistoryRepository;
	private final AchievementRepository achievementRepository;
	
	public void correctPlanAchievement(MonthPlanSQL plan, AchievementHistorySQL achievementHistory, AccountSQL loginAccount) {
		if(!existsCorrect(achievementHistory)) {
			return;
		}
		BigDecimal allAchievement = allAchievementCalculation(plan);
		if(plan.getAchievement().compareTo(allAchievement) == 0) {
			return;
		}
		correctPlan(plan, allAchievement, loginAccount);
	}
	
	boolean existsCorrect(AchievementHistorySQL achievementHistory) {
		if(Objects.equals(achievementHistory.getNewInspection(), Inspection.PASSED.name())) {
			return true;
		}
		if(Objects.equals(achievementHistory.getOldInspection(), Inspection.PASSED.name()) && 
				(Objects.equals(achievementHistory.getNewInspection(), Inspection.FAILED.name()) || Objects.equals(achievementHistory.getNewInspection(), Inspection.UNINSPECTION.name()))) {
			return true;
		}
		return achievementHistory.getNewFlow() != null && Objects.equals(achievementHistory.getOldInspection(), Inspection.PASSED.name());
	}
	
	BigDecimal allAchievementCalculation(MonthPlanSQL plan) {
		return achievementRepository.findByPlanAndInspectionAndHasDeletedFalse(plan, Inspection.PASSED)
									.stream()
									.map(AchievementSQL::getFlow)
									.reduce(BigDecimal.ZERO, BigDecimal::add);
	}
	
	void correctPlan(MonthPlanSQL plan, BigDecimal allAchievement, AccountSQL loginAccount) {
		PlanHistorySQL planHistory = createPlanHistorySQL(plan);
		plan.setAchievement(allAchievement);
		changeDataService.setTargetId(plan, planHistory);
		planHistory.setNewAchievement(allAchievement);
		changeDataService.changeData(loginAccount, plan, monthPlanRepository, planHistory, planHistoryRepository);
	}
	
	public PlanHistorySQL createPlanHistorySQL(MonthPlanSQL plan) {
		return PlanHistorySQL.builder()
				.baseMaterialHistory(BaseMaterialHistory.builder()
						.oldMaterialId(plan.getMaterial().getId())
						.oldName(plan.getMaterial().getName())
						.oldDestination(plan.getMaterial().getDestination())
						.build())
				.oldYear(plan.getYear())
				.oldMonth(plan.getMonth())
				.oldFlow(plan.getFlow())
				.oldAchievement(plan.getAchievement())
				.oldShipping(plan.getShipping())
				.oldAdjustment(plan.getAdjustment())
				.oldRemaining(plan.getRemaining())
				.hasDeletedOld(plan.getHasDeleted())
				.build();
	}
}
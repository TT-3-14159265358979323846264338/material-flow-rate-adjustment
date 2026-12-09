package com.example.material_flow_rate_adjustment.authpage.managerpage.correctplan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.authpage.AccountRepositoryService;
import com.example.material_flow_rate_adjustment.authpage.CorrectPlanAchievementService;
import com.example.material_flow_rate_adjustment.authpage.MonthPlanRepositoryService;
import com.example.material_flow_rate_adjustment.authpage.ChangeDataService;
import com.example.material_flow_rate_adjustment.savedata.historydata.PlanHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.PlanHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanSQL;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CorrectPlanService {
	private final MonthPlanRepository monthPlanRepository;
	private final MaterialRepository materialRepository;
	private final PlanHistoryRepository historyRepository;
	private final ChangeDataService changeDataService;
	private final AccountRepositoryService accountRepositoryService;
	private final MonthPlanRepositoryService monthPlanRepositoryService;
	private final CorrectPlanAchievementService correctPlanAchievementService;
	
	@Transactional
	public String correctPlan(int id, CorrectPlanRecord data, String loginUser) {
		AccountSQL account = accountRepositoryService.getAccountSQL(loginUser);
		MonthPlanSQL plan = monthPlanRepositoryService.getMonthPlanSQL(id);
		PlanHistorySQL newHistory = correctPlanAchievementService.createPlanHistorySQL(plan);
		if(data.isDeleted()) {
			delete(account, plan, newHistory);
			return "計画情報を削除しました";
		}
		setMaterial(plan, newHistory, data.materialId());
		setYear(plan, newHistory, data.year());
		setMonth(plan, newHistory, data.month());
		changeDataService.notNullMethod(newHistory, () -> monthPlanRepositoryService.validPlan(plan.getMaterial().getId(), plan.getYear(), plan.getMonth(), true));
		setFlow(plan, newHistory, data.flow());
		saveData(account, plan, newHistory);
		return "計画情報を修正しました";
	}
	
	void setMaterial(MonthPlanSQL plan, PlanHistorySQL newHistory, Integer materialId) {
		Optional<MaterialSQL> materialOptional = materialRepository.findById(materialId);
		if(!materialOptional.isPresent()) {
			return;
		}
		MaterialSQL material = materialOptional.get();
		if(material.equals(plan.getMaterial())) {
			return;
		}
		changeDataService.setTargetId(plan, newHistory);
		newHistory.setNewMaterialId(material.getId());
		newHistory.setNewName(material.getName());
		newHistory.setNewDestination(material.getDestination());
		plan.setMaterial(material);
	}
	
	void setYear(MonthPlanSQL plan, PlanHistorySQL newHistory, Integer year) {
		if(changeDataService.isNotChanged(plan.getYear(), year)) {
			return;
		}
		changeDataService.setTargetId(plan, newHistory);
		newHistory.setNewYear(year);
		plan.setYear(year);
		plan.setPlanDate(LocalDate.of(year, plan.getMonth(), 1));
	}
	
	void setMonth(MonthPlanSQL plan, PlanHistorySQL newHistory, Integer month) {
		if(changeDataService.isNotChanged(plan.getMonth(), month)) {
			return;
		}
		changeDataService.setTargetId(plan, newHistory);
		newHistory.setNewMonth(month);
		plan.setMonth(month);
		plan.setPlanDate(LocalDate.of(plan.getYear(), month, 1));
	}
	
	void setFlow(MonthPlanSQL plan, PlanHistorySQL newHistory, BigDecimal flow) {
		if(changeDataService.isNotChanged(plan.getFlow(), flow)) {
			return;
		}
		changeDataService.setTargetId(plan, newHistory);
		newHistory.setNewFlow(flow);
		plan.setFlow(flow);
	}
	
	void saveData(AccountSQL account, MonthPlanSQL plan, PlanHistorySQL newHistory) {
		changeDataService.changeData(account, plan, monthPlanRepository, newHistory, historyRepository);
	}
	
	void delete(AccountSQL account, MonthPlanSQL plan, PlanHistorySQL newHistory) {
		changeDataService.deleteData(account, plan, monthPlanRepository, newHistory, historyRepository);
	}
}
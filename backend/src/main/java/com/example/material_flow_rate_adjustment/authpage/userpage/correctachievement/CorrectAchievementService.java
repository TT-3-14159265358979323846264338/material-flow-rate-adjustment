package com.example.material_flow_rate_adjustment.authpage.userpage.correctachievement;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.authpage.AccountRepositoryService;
import com.example.material_flow_rate_adjustment.authpage.AchievementRepositoryService;
import com.example.material_flow_rate_adjustment.authpage.CorrectPlanAchievementService;
import com.example.material_flow_rate_adjustment.authpage.ChangeDataService;
import com.example.material_flow_rate_adjustment.savedata.historydata.AchievementHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.AchievementHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.historydata.BaseMaterialHistory;
import com.example.material_flow_rate_adjustment.savedata.historydata.BasePlanHistory;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.Inspection;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CorrectAchievementService {
	private final AchievementRepository achievementRepository;
	private final AchievementHistoryRepository historyRepository;
	private final ChangeDataService changeDataService;
	private final AccountRepositoryService accountRepositoryService;
	private final AchievementRepositoryService achievementRepositoryService;
	private final CorrectPlanAchievementService correctPlanAchievementService;
	
	@Transactional
	public String correctAchievement(int id, CorrectAchievementRecord data, String loginUser) {
		AccountSQL account = accountRepositoryService.getAccountSQL(loginUser);
		AchievementSQL achievement = achievementRepositoryService.getAchievementSQL(id);
		AchievementHistorySQL newHistory = createHistorySQL(achievement);
		if(data.isDeleted()) {
			delete(account, achievement, newHistory);
			return "実績を取り消しました";
		}
		setDate(achievement, newHistory, data.date());
		setLot(achievement, newHistory, data.lot());
		changeDataService.notNullMethod(newHistory, () -> achievementRepositoryService.validAchievement(achievement.getLot(), achievement.getDate(), true));
		setFlow(achievement, newHistory, data.flow());
		setInspection(achievement, newHistory, data.inspection());
		saveData(account, achievement, newHistory);
		correctPlanAchievementService.correctPlanAchievement(achievement.getPlan(), newHistory, account);
		return "実績を修正しました";
	}
	
	AchievementHistorySQL createHistorySQL(AchievementSQL achievement) {
		return AchievementHistorySQL.builder()
				.oldUserName(achievement.getUserName())
				.basePlanHistory(BasePlanHistory.builder()
									.oldPlanId(achievement.getPlan().getId())
									.oldYear(achievement.getPlan().getYear())
									.oldMonth(achievement.getPlan().getMonth())
									.build())
				.baseMaterialHistory(BaseMaterialHistory.builder()
										.oldMaterialId(achievement.getPlan().getMaterial().getId())
										.oldName(achievement.getPlan().getMaterial().getName())
										.oldDestination(achievement.getPlan().getMaterial().getDestination())
										.build())
				.oldDate(achievement.getDate())
				.oldLot(achievement.getLot())
				.oldFlow(achievement.getFlow())
				.oldInspection(achievement.getInspection().name())
				.hasDeletedOld(achievement.getHasDeleted())
				.build();
	}
	
	void setDate(AchievementSQL achievement, AchievementHistorySQL newHistory, LocalDate date) {
		if(changeDataService.isNotChanged(achievement.getDate(), date)) {
			return;
		}
		changeDataService.setTargetId(achievement, newHistory);
		newHistory.setNewDate(date);
		achievement.setDate(date);
	}
	
	void setLot(AchievementSQL achievement, AchievementHistorySQL newHistory, String lot) {
		if(changeDataService.isNotChanged(achievement.getLot(), lot)) {
			return;
		}
		changeDataService.setTargetId(achievement, newHistory);
		newHistory.setNewLot(lot);
		achievement.setLot(lot);
	}
	
	void setFlow(AchievementSQL achievement, AchievementHistorySQL newHistory, BigDecimal flow) {
		if(changeDataService.isNotChanged(achievement.getFlow(), flow)) {
			return;
		}
		changeDataService.setTargetId(achievement, newHistory);
		newHistory.setNewFlow(flow);
		achievement.setFlow(flow);
	}
	
	void setInspection(AchievementSQL achievement, AchievementHistorySQL newHistory, Inspection inspection) {
		if(changeDataService.isNotChanged(achievement.getInspection(), inspection)) {
			return;
		}
		changeDataService.setTargetId(achievement, newHistory);
		newHistory.setNewInspection(inspection.name());
		achievement.setInspection(inspection);
	}
	
	void saveData(AccountSQL account, AchievementSQL achievement, AchievementHistorySQL newHistory) {
		changeDataService.changeData(account, achievement, achievementRepository, newHistory, historyRepository);
	}
	
	void delete(AccountSQL account, AchievementSQL achievement, AchievementHistorySQL newHistory) {
		changeDataService.deleteData(account, achievement, achievementRepository, newHistory, historyRepository);
	}
}
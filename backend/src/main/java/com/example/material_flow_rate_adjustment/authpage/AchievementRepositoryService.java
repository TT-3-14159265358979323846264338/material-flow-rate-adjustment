package com.example.material_flow_rate_adjustment.authpage;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.example.material_flow_rate_adjustment.errorhandling.DataBaseException;
import com.example.material_flow_rate_adjustment.errorhandling.NotFindException;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementSQL;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AchievementRepositoryService {
	private static final int LOT_RANGE = 6;
	private final AchievementRepository achievementRepository;
	
	public AchievementSQL getAchievementSQL(int id) {
		return achievementRepository.findWithEntityGraphById(id).orElseThrow(() -> new NotFindException("実績が見つかりません"));
	}
	
	public void validAchievement(String lot, LocalDate date, boolean hasChanged) {
		//変更する時はcountByで自分自身が必ず見つかるので、countを1にしておく必要がある
		int count = hasChanged? 1: 0;
		if(count < achievementRepository.countByLotAndDateBetweenAndHasDeletedFalse(lot, date.minusMonths(LOT_RANGE), date.plusMonths(LOT_RANGE))) {
			throw new DataBaseException("前後6ヶ月以内の同Lotは登録できません");
		}
	}
}
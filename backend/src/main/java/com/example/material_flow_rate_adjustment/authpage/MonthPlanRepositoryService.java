package com.example.material_flow_rate_adjustment.authpage;

import org.springframework.stereotype.Service;

import com.example.material_flow_rate_adjustment.errorhandling.DataBaseException;
import com.example.material_flow_rate_adjustment.errorhandling.NotFindException;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanSQL;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MonthPlanRepositoryService {
	private final MonthPlanRepository monthPlanRepository;
	
	public MonthPlanSQL getMonthPlanSQL(int id) {
		return monthPlanRepository.findWithEntityGraphById(id).orElseThrow(() -> new NotFindException("計画が見つかりません"));
	}
	
	public void validPlan(int id, int year, int month, boolean hasChanged) {
		//変更する時はcountByで自分自身が必ず見つかるので、countを1にしておく必要がある
		int count = hasChanged? 1: 0;
		if(count < monthPlanRepository.countByMaterial_IdAndYearAndMonthAndHasDeletedFalse(id, year, month)) {
			throw new DataBaseException("同計画は登録できません");
		}
	}
}
package com.example.material_flow_rate_adjustment.savedata.historydata;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistoryRepositoryIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAchievementHistory;

@SpringBootTest
@ActiveProfiles("test")
class AchievementHistoryRepositoryIT extends BaseHistoryRepositoryIT<AchievementHistoryRepository, AchievementHistorySQL, DefaultAchievementHistory>{
	@Autowired
	private AchievementHistoryRepository achievementHistoryRepository;

	@Override
	protected AchievementHistoryRepository repository() {
		return achievementHistoryRepository;
	}
	
	@Override
	protected DefaultAchievementHistory[] targetEnum() {
		return DefaultAchievementHistory.values();
	}
}
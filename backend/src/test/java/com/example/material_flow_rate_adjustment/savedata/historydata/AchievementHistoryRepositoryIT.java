package com.example.material_flow_rate_adjustment.savedata.historydata;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistoryRepositoryIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAchievementHistory;

@SpringBootTest
@ActiveProfiles("test")
class AchievementHistoryRepositoryIT extends BaseHistoryRepositoryIT<AchievementHistoryRepository, AchievementHistorySQL, DefaultAchievementHistory>{
	@Autowired
	private AchievementHistoryRepository achievementHistoryRepository;
	
	@Autowired
	private EntityManager entityManager;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Override
	protected AchievementHistoryRepository repository() {
		return achievementHistoryRepository;
	}
	
	@Override
	protected DefaultAchievementHistory[] targetEnum() {
		return DefaultAchievementHistory.values();
	}

	@Override
	protected EntityManager entityManager() {
		return entityManager;
	}

	@Override
	protected JdbcTemplate jdbcTemplate() {
		return jdbcTemplate;
	}
}
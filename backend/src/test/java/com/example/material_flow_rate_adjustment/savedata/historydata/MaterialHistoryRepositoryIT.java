package com.example.material_flow_rate_adjustment.savedata.historydata;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistoryRepositoryIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterialHistory;

@SpringBootTest
@ActiveProfiles("test")
class MaterialHistoryRepositoryIT extends BaseHistoryRepositoryIT<MaterialHistoryRepository, MaterialHistorySQL, DefaultMaterialHistory>{
	@Autowired
	private MaterialHistoryRepository materialHistoryRepository;
	
	@Autowired
	private EntityManager entityManager;
	
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	@Override
	protected MaterialHistoryRepository repository() {
		return materialHistoryRepository;
	}
	
	@Override
	protected DefaultMaterialHistory[] targetEnum() {
		return DefaultMaterialHistory.values();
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
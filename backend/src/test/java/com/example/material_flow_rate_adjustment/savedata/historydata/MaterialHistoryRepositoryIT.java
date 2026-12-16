package com.example.material_flow_rate_adjustment.savedata.historydata;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.example.material_flow_rate_adjustment.commontest.BaseHistoryRepositoryIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterialHistory;

@SpringBootTest
@ActiveProfiles("test")
class MaterialHistoryRepositoryIT extends BaseHistoryRepositoryIT<MaterialHistoryRepository, MaterialHistorySQL, DefaultMaterialHistory>{
	@Autowired
	private MaterialHistoryRepository materialHistoryRepository;
	
	@Override
	protected MaterialHistoryRepository repository() {
		return materialHistoryRepository;
	}
	
	@Override
	protected DefaultMaterialHistory[] targetEnum() {
		return DefaultMaterialHistory.values();
	}
}
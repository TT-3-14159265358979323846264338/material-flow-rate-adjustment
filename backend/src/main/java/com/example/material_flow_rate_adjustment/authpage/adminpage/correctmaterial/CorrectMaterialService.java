package com.example.material_flow_rate_adjustment.authpage.adminpage.correctmaterial;

import java.math.BigDecimal;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.authpage.AccountRepositoryService;
import com.example.material_flow_rate_adjustment.authpage.MaterialRepositoryService;
import com.example.material_flow_rate_adjustment.authpage.ChangeDataService;
import com.example.material_flow_rate_adjustment.savedata.historydata.MaterialHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.MaterialHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CorrectMaterialService {
	private final MaterialRepository materialRepository;
	private final MaterialHistoryRepository historyRepository;
	private final ChangeDataService changeDataService;
	private final AccountRepositoryService accountRepositoryService;
	private final MaterialRepositoryService materialRepositoryService;
	
	@Transactional
	public String correctMaterial(int id, CorrectMaterialRecord data, String loginUser) {
		AccountSQL account = accountRepositoryService.getAccountSQL(loginUser);
		MaterialSQL material = materialRepositoryService.getMaterialSQL(id);
		MaterialHistorySQL newHistory = createHistorySQL(material);
		if(data.isDeleted()) {
			delete(account, material, newHistory);
			return "製品情報を削除しました";
		}
		setName(material, newHistory, data.newName());
		setDestination(material, newHistory, data.newDestination());
		changeDataService.notNullMethod(newHistory, () -> materialRepositoryService.validMaterial(material.getName(), material.getDestination(), true));
		setBase(material, newHistory, data.newBase());
		setUnit(material, newHistory, data.newUnit());
		saveData(account, material, newHistory);
		return "製品情報を修正しました";
	}
	
	MaterialHistorySQL createHistorySQL(MaterialSQL material) {
		return MaterialHistorySQL.builder()
				.oldName(material.getName())
				.oldDestination(material.getDestination())
				.oldBase(material.getBase())
				.oldUnit(material.getUnit())
				.hasDeletedOld(material.getHasDeleted())
				.build();
	}
	
	void setName(MaterialSQL material, MaterialHistorySQL newHistory, String newName) {
		if(changeDataService.isNotChanged(material.getName(), newName)) {
			return;
		}
		changeDataService.setTargetId(material, newHistory);
		newHistory.setNewName(newName);
		material.setName(newName);
	}
	
	void setDestination(MaterialSQL material, MaterialHistorySQL newHistory, String destination) {
		if(changeDataService.isNotChanged(material.getDestination(), destination)) {
			return;
		}
		changeDataService.setTargetId(material, newHistory);
		newHistory.setNewDestination(destination);
		material.setDestination(destination);
	}
	
	void setBase(MaterialSQL material, MaterialHistorySQL newHistory, BigDecimal base) {
		if(Objects.equals(material.getBase(), base)) {
			return;
		}
		changeDataService.setTargetId(material, newHistory);
		newHistory.setNewBase(base);
		material.setBase(base);
	}
	
	void setUnit(MaterialSQL material, MaterialHistorySQL newHistory, String unit) {
		if(changeDataService.isNotChanged(material.getUnit(), unit)) {
			return;
		}
		changeDataService.setTargetId(material, newHistory);
		newHistory.setNewUnit(unit);
		material.setUnit(unit);
	}
	
	void saveData(AccountSQL account, MaterialSQL material, MaterialHistorySQL newHistory) {
		changeDataService.changeData(account, material, materialRepository, newHistory, historyRepository);
	}
	
	void delete(AccountSQL account, MaterialSQL material, MaterialHistorySQL newHistory) {
		changeDataService.deleteData(account, material, materialRepository, newHistory, historyRepository);
	}
}
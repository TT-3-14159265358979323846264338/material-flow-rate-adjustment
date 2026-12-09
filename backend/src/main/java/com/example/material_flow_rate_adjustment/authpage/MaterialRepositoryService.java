package com.example.material_flow_rate_adjustment.authpage;

import org.springframework.stereotype.Service;

import com.example.material_flow_rate_adjustment.errorhandling.DataBaseException;
import com.example.material_flow_rate_adjustment.errorhandling.NotFindException;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MaterialRepositoryService {
	private final MaterialRepository materialRepository;
	
	public MaterialSQL getMaterialSQL(int id) {
		return materialRepository.findById(id).orElseThrow(() -> new NotFindException("製品が見つかりません"));
	}
	
	public void validMaterial(String name, String destination, boolean hasChanged) {
		//変更する時はcountByで自分自身が必ず見つかるので、countを1にしておく必要がある
		int count = hasChanged? 1: 0;
		if(count < materialRepository.countByNameAndDestinationAndHasDeletedFalse(name, destination)) {
			throw new DataBaseException("同製品は登録できません");
		}
	}
}
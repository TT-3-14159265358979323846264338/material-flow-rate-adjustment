package com.example.material_flow_rate_adjustment.defaulttestdata;

import com.example.material_flow_rate_adjustment.savedata.historydata.BaseMaterialHistory;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DefaultBaseMaterialHistory {
	DUMMY_0(1, 2, "ON_0", "NN_0", "OD_0", "ND_0"),
	DUMMY_1(11, 12, "ON_1", "NN_1", "OD_1", "ND_1");
	
	private final Integer oldMaterialId;
	private final Integer newMaterialId;
	private final String oldName;
	private final String newName;
	private final String oldDestination;
	private final String newDestination;
	
	public BaseMaterialHistory getSQL() {
		return BaseMaterialHistory.builder()
				.oldMaterialId(oldMaterialId)
				.newMaterialId(newMaterialId)
				.oldName(oldName)
				.newName(newName)
				.oldDestination(oldDestination)
				.newDestination(newDestination)
				.build();
	}
}
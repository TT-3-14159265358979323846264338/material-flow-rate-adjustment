package com.example.material_flow_rate_adjustment.defaulttestdata;

import java.math.BigDecimal;

import com.example.material_flow_rate_adjustment.savedata.historydata.MaterialHistorySQL;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DefaultMaterialHistory implements BaseHistorySQLNoJoinColumn<MaterialHistorySQL>{
	DUMMY_0("ON_0", "NN_0", "OD_0", "ND_0", new BigDecimal("10.5"), new BigDecimal("20.5"), "OU_0", "NU_0", DefaultBaseHistory.DUMMY_0),
	DUMMY_1("ON_1", "NN_1", "OD_1", "ND_1", new BigDecimal("11.5"), new BigDecimal("21.5"), "OU_1", "NU_1", DefaultBaseHistory.DUMMY_0);
	
	private final String oldName;
	private final String newName;
	private final String oldDestination;
	private final String newDestination;
	private final BigDecimal oldBase;
	private final BigDecimal newBase;
	private final String oldUnit;
	private final String newUnit;
	private final DefaultBaseHistory defaultBaseHistory;
	
	@Override
	public String tableName() {
		return "material_history";
	}
	
	@Override
	public MaterialHistorySQL getSQL() {
		return MaterialHistorySQL.builder()
				.oldName(oldName)
				.newName(newName)
				.oldDestination(oldDestination)
				.newDestination(newDestination)
				.oldBase(oldBase)
				.newBase(newBase)
				.oldUnit(oldUnit)
				.newUnit(newUnit)
				.targetId(defaultBaseHistory.getTargetId())
				.hasDeletedOld(defaultBaseHistory.getHasDeletedOld())
				.hasDeletedNew(defaultBaseHistory.getHasDeletedNew())
				.action(defaultBaseHistory.getAction())
				.actionId(defaultBaseHistory.getActionId())
				.actionUser(defaultBaseHistory.getActionUser())
				.build();
	}
}
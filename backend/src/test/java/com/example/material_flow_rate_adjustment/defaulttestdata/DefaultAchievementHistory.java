package com.example.material_flow_rate_adjustment.defaulttestdata;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.material_flow_rate_adjustment.savedata.historydata.AchievementHistorySQL;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DefaultAchievementHistory implements BaseHistorySQLNoJoinColumn<AchievementHistorySQL>{
	DUMMY_0("OUN_0", "NUN_0", DefaultBasePlanHistory.DUMMY_0, DefaultBaseMaterialHistory.DUMMY_0, LocalDate.of(2026, 11, 11), LocalDate.of(2026, 11, 12), 
			"OL_0", "NL_0", new BigDecimal("10.5"), new BigDecimal("11.5"), "OI_0", "NI_0", DefaultBaseHistory.DUMMY_0),
	DUMMY_1("OUN_1", "NUN_1", DefaultBasePlanHistory.DUMMY_1, DefaultBaseMaterialHistory.DUMMY_1, LocalDate.of(2026, 11, 21), LocalDate.of(2026, 11, 22), 
			"OL_1", "NL_1", new BigDecimal("21.5"), new BigDecimal("21.5"), "OI_1", "NI_1", DefaultBaseHistory.DUMMY_1);
	
	private final String oldUserName;
	private final String newUserName;
	private final DefaultBasePlanHistory basePlanHistory;
	private final DefaultBaseMaterialHistory baseMaterialHistory;
	private final LocalDate oldDate;
	private final LocalDate newDate;
	
	private final String oldLot;
	private final String newLot;
	private final BigDecimal oldFlow;
	private final BigDecimal newFlow;
	private final String oldInspection;
	private final String newInspection;
	private final DefaultBaseHistory defaultBaseHistory;

	@Override
	public String tableName() {
		return "achievement_history";
	}

	@Override
	public AchievementHistorySQL getSQL() {
		return AchievementHistorySQL.builder()
				.oldUserName(oldUserName)
				.newUserName(newUserName)
				.basePlanHistory(basePlanHistory.getSQL())
				.baseMaterialHistory(baseMaterialHistory.getSQL())
				.oldDate(oldDate)
				.newDate(newDate)
				.oldLot(oldLot)
				.newLot(newLot)
				.oldFlow(oldFlow)
				.newFlow(newFlow)
				.oldInspection(oldInspection)
				.newInspection(newInspection)
				.targetId(defaultBaseHistory.getTargetId())
				.hasDeletedOld(defaultBaseHistory.getHasDeletedOld())
				.hasDeletedNew(defaultBaseHistory.getHasDeletedNew())
				.action(defaultBaseHistory.getAction())
				.actionId(defaultBaseHistory.getActionId())
				.actionUser(defaultBaseHistory.getActionUser())
				.build();
	}
}
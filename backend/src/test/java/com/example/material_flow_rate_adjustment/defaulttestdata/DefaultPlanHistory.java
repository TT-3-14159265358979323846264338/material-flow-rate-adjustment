package com.example.material_flow_rate_adjustment.defaulttestdata;

import java.math.BigDecimal;

import com.example.material_flow_rate_adjustment.savedata.historydata.PlanHistorySQL;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DefaultPlanHistory implements BaseHistorySQLNoJoinColumn<PlanHistorySQL>{
	DUMMY_0(DefaultBaseMaterialHistory.DUMMY_0, 2026, 2027, 1, 2, new BigDecimal("10.5"), new BigDecimal("11.5"), new BigDecimal("12.5"), new BigDecimal("13.5"), 
			new BigDecimal("14.5"), new BigDecimal("15.5"),new BigDecimal("16.5"), new BigDecimal("17.5"), new BigDecimal("18.5"), new BigDecimal("19.5"), 
			DefaultBaseHistory.DUMMY_0),
	DUMMY_1(DefaultBaseMaterialHistory.DUMMY_1, 2028, 2029, 11, 12, new BigDecimal("20.5"), new BigDecimal("21.5"), new BigDecimal("22.5"), new BigDecimal("23.5"), 
			new BigDecimal("24.5"), new BigDecimal("25.5"),new BigDecimal("26.5"), new BigDecimal("27.5"), new BigDecimal("28.5"), new BigDecimal("29.5"), 
			DefaultBaseHistory.DUMMY_1);
	
	private final DefaultBaseMaterialHistory baseMaterialHistory;
	private final Integer oldYear;
	private final Integer newYear;
	private final Integer oldMonth;
	private final Integer newMonth;
	private final BigDecimal oldFlow;
	private final BigDecimal newFlow;
	private final BigDecimal oldAchievement;
	private final BigDecimal newAchievement;
	
	private final BigDecimal oldShipping;
	private final BigDecimal newShipping;
	private final BigDecimal oldAdjustment;
	private final BigDecimal newAdjustment;
	private final BigDecimal oldRemaining;
	private final BigDecimal newRemaining;
	
	private final DefaultBaseHistory defaultBaseHistory;
	
	@Override
	public String tableName() {
		return "plan_history";
	}
	
	@Override
	public PlanHistorySQL getSQL() {
		return PlanHistorySQL.builder()
				.baseMaterialHistory(baseMaterialHistory.getSQL())
				.oldYear(oldYear)
				.newYear(newYear)
				.oldMonth(oldMonth)
				.newMonth(newMonth)
				.oldFlow(oldFlow)
				.newFlow(newFlow)
				.oldAchievement(oldAchievement)
				.newAchievement(newAchievement)
				.oldShipping(oldShipping)
				.newShipping(newShipping)
				.oldAdjustment(oldAdjustment)
				.newAdjustment(newAdjustment)
				.oldRemaining(oldRemaining)
				.newRemaining(newRemaining)
				.targetId(defaultBaseHistory.getTargetId())
				.hasDeletedOld(defaultBaseHistory.getHasDeletedOld())
				.hasDeletedNew(defaultBaseHistory.getHasDeletedNew())
				.action(defaultBaseHistory.getAction())
				.actionId(defaultBaseHistory.getActionId())
				.actionUser(defaultBaseHistory.getActionUser())
				.build();
	}
}
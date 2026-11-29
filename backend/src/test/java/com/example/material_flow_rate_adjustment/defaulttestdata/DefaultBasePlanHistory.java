package com.example.material_flow_rate_adjustment.defaulttestdata;

import com.example.material_flow_rate_adjustment.savedata.historydata.BasePlanHistory;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DefaultBasePlanHistory {
	DUMMY_0(1, 2, 2026, 2027, 1, 2),
	DUMMY_1(11, 12, 2036, 2037, 11, 12);
	
	private final Integer oldPlanId;
	private final Integer newPlanId;
	private final Integer oldYear;
	private final Integer newYear;
	private final Integer oldMonth;
	private final Integer newMonth;
	
	public BasePlanHistory getSQL() {
		return BasePlanHistory.builder()
				.oldPlanId(oldPlanId)
				.newPlanId(newPlanId)
				.oldYear(oldYear)
				.newYear(newYear)
				.oldMonth(oldMonth)
				.newMonth(newMonth)
				.build();
	}
}
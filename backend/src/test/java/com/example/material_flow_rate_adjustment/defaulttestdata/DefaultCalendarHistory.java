package com.example.material_flow_rate_adjustment.defaulttestdata;

import java.time.LocalDate;

import com.example.material_flow_rate_adjustment.savedata.historydata.CalendarHistorySQL;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DefaultCalendarHistory implements BaseHistorySQLNoJoinColumn<CalendarHistorySQL>{
	DUMMY_0(DefaultBaseMaterialHistory.DUMMY_0, LocalDate.of(2026, 11, 11), LocalDate.of(2026, 11, 12), "OT_0", "NT_0", DefaultBaseHistory.DUMMY_0),
	DUMMY_1(DefaultBaseMaterialHistory.DUMMY_1, LocalDate.of(2026, 11, 21), LocalDate.of(2026, 11, 22), "OT_1", "NT_1", DefaultBaseHistory.DUMMY_0);
	
	private final DefaultBaseMaterialHistory baseMaterialHistory;
	private final LocalDate oldHoliday;
	private final LocalDate newHoliday;
	private final String oldType;
	private final String newType;
	private final DefaultBaseHistory defaultBaseHistory;
	
	@Override
	public String tableName() {
		return "calendar_history";
	}
	
	@Override
	public CalendarHistorySQL getSQL() {
		return CalendarHistorySQL.builder()
				.baseMaterialHistory(baseMaterialHistory.getSQL())
				.oldHoliday(oldHoliday)
				.newHoliday(newHoliday)
				.oldType(oldType)
				.newType(newType)
				.targetId(defaultBaseHistory.getTargetId())
				.hasDeletedOld(defaultBaseHistory.getHasDeletedOld())
				.hasDeletedNew(defaultBaseHistory.getHasDeletedNew())
				.action(defaultBaseHistory.getAction())
				.actionId(defaultBaseHistory.getActionId())
				.actionUser(defaultBaseHistory.getActionUser())
				.build();
	}
}
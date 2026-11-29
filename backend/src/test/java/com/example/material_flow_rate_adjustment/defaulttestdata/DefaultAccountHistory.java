package com.example.material_flow_rate_adjustment.defaulttestdata;

import com.example.material_flow_rate_adjustment.savedata.historydata.AccountHistorySQL;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DefaultAccountHistory implements BaseHistorySQLNoJoinColumn<AccountHistorySQL>{
	DUMMY_0("OLU_0", "NLU_0", "ODU_0", "NDU_0", "OR_0", "NR_0", DefaultBaseHistory.DUMMY_0),
	DUMMY_1("OLU_1", "NLU_1", "ODU_1", "NDU_1", "OR_1", "NR_1", DefaultBaseHistory.DUMMY_1);
	
	private final String oldLoginUser;
	private final String newLoginUser;
	private final String oldDisplayedUser;
	private final String newDisplayedUser;
	private final String oldRole;
	private final String newRole;
	private final DefaultBaseHistory defaultBaseHistory;
	
	@Override
	public String tableName() {
		return "account_history";
	}
	
	@Override
	public AccountHistorySQL getSQL() {
		return AccountHistorySQL.builder()
						.oldLoginUser(oldLoginUser)
						.newLoginUser(newLoginUser)
						.oldDisplayedUser(oldDisplayedUser)
						.newDisplayedUser(newDisplayedUser)
						.oldRole(oldRole)
						.newRole(newRole)
						.targetId(defaultBaseHistory.getTargetId())
						.hasDeletedOld(defaultBaseHistory.getHasDeletedOld())
						.hasDeletedNew(defaultBaseHistory.getHasDeletedNew())
						.action(defaultBaseHistory.getAction())
						.actionId(defaultBaseHistory.getActionId())
						.actionUser(defaultBaseHistory.getActionUser())
						.build();
	}
}
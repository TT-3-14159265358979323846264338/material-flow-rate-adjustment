package com.example.material_flow_rate_adjustment.defaulttestdata;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DefaultBaseHistory {
	DUMMY_0(0, false, true, "A_0", 0, "AU_0", LocalDate.of(2026, 11, 1)),
	DUMMY_1(1, false, true, "A_1", 1, "AU_1", LocalDate.of(2026, 11, 2));
	
	private final Integer targetId;
	private final Boolean hasDeletedOld;
	private final Boolean hasDeletedNew;
	private final String action;
	private final Integer actionId;
	private final String actionUser;
	private final LocalDate createdDate;
}
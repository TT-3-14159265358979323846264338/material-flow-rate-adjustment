package com.example.material_flow_rate_adjustment.defaulttestdata;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanSQL;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DefaultPlan implements BaseSQLJoinColumn<MonthPlanSQL, MaterialSQL>{
	DUMMY_0(2026, 11, new BigDecimal("17.5"), new BigDecimal("11.5"), new BigDecimal("12.5"), new BigDecimal("13.5"), new BigDecimal("14.5"), false),
	DUMMY_1(2026, 12, new BigDecimal("27.5"), new BigDecimal("21.5"), new BigDecimal("22.5"), new BigDecimal("23.5"), new BigDecimal("24.5"), false),
	DUMMY_2(2027, 2, new BigDecimal("37.5"), new BigDecimal("31.5"), new BigDecimal("32.5"), new BigDecimal("33.5"), new BigDecimal("34.5"), false),
	DUMMY_3(2027, 1, new BigDecimal("47.5"), new BigDecimal("41.5"), new BigDecimal("42.5"), new BigDecimal("43.5"), new BigDecimal("44.5"), true);
	
	private final int year;
	private final int month;
	private final BigDecimal flow;
	private final BigDecimal achievement;
	private final BigDecimal shipping;
	private final BigDecimal adjustment;
	private final BigDecimal remaining;
	private final boolean hasDeleted;
	
	public LocalDate getDate() {
		return LocalDate.of(year, month, 1);
	}
	
	public YearMonth getYearMonth() {
		return YearMonth.of(year, month);
	}
	
	@Override
	public MonthPlanSQL getSQL(MaterialSQL material) {
		return MonthPlanSQL.builder()
				.material(material)
				.year(year)
				.month(month)
				.planDate(getDate())
				.flow(flow)
				.achievement(achievement)
				.shipping(shipping)
				.adjustment(adjustment)
				.remaining(remaining)
				.hasDeleted(hasDeleted)
				.build();
	}
}
package com.example.material_flow_rate_adjustment.authpage;

import static org.assertj.core.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransformServiceTest {
	
	@InjectMocks
	private TransformService transformService;
	
	@ParameterizedTest
	@CsvSource({"1, 2, 1", "1.5, 2, 2", "dummy, 2, 2", ", 2, 2"})
	void transformInteger(String value, Integer base, Integer expected) {
		Integer result = transformService.integerValue(value, base);
		assertThat(result).isEqualTo(expected);
	}
	
	@ParameterizedTest
	@MethodSource("minSourceString")
	void transformMinDateByStringToLocalDate(Object year, Object month, YearMonth yearMonth) {
		LocalDate result = transformService.minDate(Objects.toString(year, null), Objects.toString(month, null));
		assertThat(result).isEqualTo(minDate(yearMonth));
	}
	
	@ParameterizedTest
	@MethodSource("minSource")
	void transformMinDateByIntegerToLocalDate(Integer year, Integer month, YearMonth yearMonth) {
		LocalDate result = transformService.minDate(year, month);
		assertThat(result).isEqualTo(minDate(yearMonth));
	}
	
	@ParameterizedTest
	@MethodSource("minSourceString")
	void transformMinDateTimeByStringToLocalDate(Object year, Object month, YearMonth yearMonth) {
		LocalDateTime result = transformService.minDateTime(Objects.toString(year, null), Objects.toString(month, null));
		assertThat(result).isEqualTo(minDateTime(yearMonth));
	}
	
	@ParameterizedTest
	@MethodSource("minSource")
	void transformMinDateTimeByIntegerToLocalDate(Integer year, Integer month, YearMonth yearMonth) {
		LocalDateTime result = transformService.minDateTime(year, month);
		assertThat(result).isEqualTo(minDateTime(yearMonth));
	}
	
	LocalDate minDate(YearMonth yearMonth) {
		return yearMonth.atDay(1);
	}
	
	LocalDateTime minDateTime(YearMonth yearMonth) {
		return minDate(yearMonth).atStartOfDay();
	}
	
	static Stream<Arguments> minSource(){
		return Stream.of(
				Arguments.of(2026, 2, "2026-02"),
				Arguments.of(null, 2, "1000-02"),
				Arguments.of(2026, null, "2026-01"),
				Arguments.of(999, 2, "1000-02"),
				Arguments.of(10000, 2, "1000-02"),
				Arguments.of(2026, 0, "2026-01"),
				Arguments.of(2026, 13, "2026-01"));
	}
	
	static Stream<Arguments> minSourceString(){
		return Stream.concat(minSource(), Stream.of(
				Arguments.of("dummy", 2, "1000-02"),
				Arguments.of(2026, "dummy", "2026-01")));
	}
	
	@ParameterizedTest
	@MethodSource("maxSourceString")
	void transformMaxDateByStringToLocalDate(Object year, Object month, YearMonth yearMonth) {
		LocalDate result = transformService.maxDate(Objects.toString(year, null), Objects.toString(month, null));
		assertThat(result).isEqualTo(maxDate(yearMonth));
	}
	
	@ParameterizedTest
	@MethodSource("maxSource")
	void transformMaxDateByIntegerToLocalDate(Integer year, Integer month, YearMonth yearMonth) {
		LocalDate result = transformService.maxDate(year, month);
		assertThat(result).isEqualTo(maxDate(yearMonth));
	}
	
	@ParameterizedTest
	@MethodSource("maxSourceString")
	void transformMaxDateTimeByStringToLocalDate(Object year, Object month, YearMonth yearMonth) {
		LocalDateTime result = transformService.maxDateTime(Objects.toString(year, null), Objects.toString(month, null));
		assertThat(result).isEqualTo(maxDateTime(yearMonth));
	}
	
	@ParameterizedTest
	@MethodSource("maxSource")
	void transformMaxDateTimeByIntegerToLocalDate(Integer year, Integer month, YearMonth yearMonth) {
		LocalDateTime result = transformService.maxDateTime(year, month);
		assertThat(result).isEqualTo(maxDateTime(yearMonth));
	}
	
	LocalDate maxDate(YearMonth yearMonth) {
		return yearMonth.atEndOfMonth();
	}
	
	LocalDateTime maxDateTime(YearMonth yearMonth) {
		return maxDate(yearMonth).atTime(LocalTime.MAX);
	}
	
	static Stream<Arguments> maxSource(){
		return Stream.of(
				Arguments.of(2026, 2, "2026-02"),
				Arguments.of(null, 2, "9999-02"),
				Arguments.of(2026, null, "2026-12"),
				Arguments.of(999, 2, "9999-02"),
				Arguments.of(10000, 2, "9999-02"),
				Arguments.of(2026, 0, "2026-12"),
				Arguments.of(2026, 13, "2026-12"));
	}
	
	static Stream<Arguments> maxSourceString(){
		return Stream.concat(maxSource(), Stream.of(
				Arguments.of("dummy", 2, "9999-02"),
				Arguments.of(2026, "dummy", "2026-12")));
	}
}
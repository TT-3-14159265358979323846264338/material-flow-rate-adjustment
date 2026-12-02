package com.example.material_flow_rate_adjustment.authpage;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import com.example.material_flow_rate_adjustment.savedata.historydata.BaseHistoryRepository;

@ExtendWith(MockitoExtension.class)
class HistoryServiceTest {
	@Spy
	private TransformService transform;
	
	@InjectMocks
	private HistoryService historyService;
	
	@Mock
	private BaseHistoryRepository<?, Integer> baseHistoryRepository;
	
	@Captor
	private ArgumentCaptor<LocalDateTime> minDateCaptor;
	
	@Captor
	private ArgumentCaptor<LocalDateTime> maxDateCaptor;
	
	@Captor
	private ArgumentCaptor<Sort> sortCaptor;
	
	@ParameterizedTest
	@MethodSource("defaultData")
	void validSerchCondition(DefaultHistoryFilterRecord data, LocalDateTime expectedMinDate, LocalDateTime expectedMaxDate, Sort expectedSort) {
		doReturn(List.of()).when(baseHistoryRepository).findByCreatedDateBetween(any(), any(), any());
		historyService.getHistory(data, baseHistoryRepository);
		verify(baseHistoryRepository).findByCreatedDateBetween(minDateCaptor.capture(), maxDateCaptor.capture(), sortCaptor.capture());
		assertThat(minDateCaptor.getValue()).isEqualTo(expectedMinDate);
		assertThat(maxDateCaptor.getValue()).isEqualTo(expectedMaxDate);
		assertThat(sortCaptor.getValue()).isEqualTo(expectedSort);
	}
	
	static Stream<Arguments> defaultData(){
		return Stream.of(
				Arguments.of(new DefaultHistoryFilterRecord(2026, 11, 2026, 12, OrderSortEnum.ASCENDING, DefaultHistorySortEnum.DATE), 
						LocalDate.of(2026, 11, 1).atStartOfDay(), LocalDate.of(2026, 12, 31).atTime(LocalTime.MAX), DefaultHistorySortEnum.DATE.getHistorySort(OrderSortEnum.ASCENDING)),
				Arguments.of(new DefaultHistoryFilterRecord(null, null, null, null, OrderSortEnum.DESCENDING, DefaultHistorySortEnum.DATE),
						LocalDate.of(1000, 1, 1).atStartOfDay(), LocalDate.of(9999, 12, 31).atTime(LocalTime.MAX), DefaultHistorySortEnum.DATE.getHistorySort(OrderSortEnum.DESCENDING)));
	}
}
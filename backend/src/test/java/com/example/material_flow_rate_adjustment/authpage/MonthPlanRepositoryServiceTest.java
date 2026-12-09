package com.example.material_flow_rate_adjustment.authpage;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.material_flow_rate_adjustment.errorhandling.DataBaseException;
import com.example.material_flow_rate_adjustment.errorhandling.NotFindException;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanSQL;

@ExtendWith(MockitoExtension.class)
class MonthPlanRepositoryServiceTest {
	@Mock
	private MonthPlanRepository monthPlanRepository;
	
	@InjectMocks
	private MonthPlanRepositoryService monthPlanRepositoryService;
	
	@Test
	void findPlan() {
		MonthPlanSQL plan = mock(MonthPlanSQL.class);
		doReturn(Optional.ofNullable(plan)).when(monthPlanRepository).findWithEntityGraphById(anyInt());
		MonthPlanSQL result = monthPlanRepositoryService.getMonthPlanSQL(0);
		assertThat(result).isEqualTo(plan);
	}
	
	@Test
	void notFindPlan() {
		doReturn(Optional.empty()).when(monthPlanRepository).findWithEntityGraphById(anyInt());
		assertThatThrownBy(() -> monthPlanRepositoryService.getMonthPlanSQL(0)).isInstanceOf(NotFindException.class);
	}
	
	@ParameterizedTest
	@CsvSource({"1, false", "2, true"})
	void findUniquePlan(int count, boolean hasChanged) {
		doReturn(count).when(monthPlanRepository).countByMaterial_IdAndYearAndMonthAndHasDeletedFalse(anyInt(), anyInt(), anyInt());
		assertThatThrownBy(() -> monthPlanRepositoryService.validPlan(0, 0, 0, hasChanged)).isInstanceOf(DataBaseException.class);
	}
	
	@ParameterizedTest
	@CsvSource({"0, false", "1, true"})
	void notFindUniquePlan(int count, boolean hasChanged) {
		doReturn(count).when(monthPlanRepository).countByMaterial_IdAndYearAndMonthAndHasDeletedFalse(anyInt(), anyInt(), anyInt());
		assertThatCode(() -> monthPlanRepositoryService.validPlan(0, 0, 0, hasChanged)).doesNotThrowAnyException();
	}
}
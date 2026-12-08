package com.example.material_flow_rate_adjustment.authpage;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
	
	@Test
	void findUniquePlan() {
		doReturn(true).when(monthPlanRepository).existsByMaterial_IdAndYearAndMonthAndHasDeletedFalse(anyInt(), anyInt(), anyInt());
		assertThatThrownBy(() -> monthPlanRepositoryService.validPlan(0, 0, 0)).isInstanceOf(DataBaseException.class);
	}
	
	@Test
	void notFindUniquePlan() {
		doReturn(false).when(monthPlanRepository).existsByMaterial_IdAndYearAndMonthAndHasDeletedFalse(anyInt(), anyInt(), anyInt());
		assertThatCode(() -> monthPlanRepositoryService.validPlan(0, 0, 0)).doesNotThrowAnyException();
	}
}
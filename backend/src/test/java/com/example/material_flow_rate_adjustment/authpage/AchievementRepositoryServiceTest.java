package com.example.material_flow_rate_adjustment.authpage;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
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
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementSQL;

@ExtendWith(MockitoExtension.class)
class AchievementRepositoryServiceTest {
	@Mock
	private AchievementRepository achievementRepository;
	
	@InjectMocks
	private AchievementRepositoryService achievementRepositoryService;
	
	@Test
	void findAchievement() {
		AchievementSQL achievement = mock(AchievementSQL.class);
		doReturn(Optional.ofNullable(achievement)).when(achievementRepository).findWithEntityGraphById(anyInt());
		AchievementSQL result = achievementRepositoryService.getAchievementSQL(0);
		assertThat(result).isEqualTo(achievement);
	}
	
	@Test
	void notFindAchievement() {
		doReturn(Optional.empty()).when(achievementRepository).findWithEntityGraphById(anyInt());
		assertThatThrownBy(() -> achievementRepositoryService.getAchievementSQL(0)).isInstanceOf(NotFindException.class);
	}
	
	@ParameterizedTest
	@CsvSource({"1, false", "2, true"})
	void findUniqueAchievement(int count, boolean hasChanged) {
		doReturn(count).when(achievementRepository).countByLotAndDateBetweenAndHasDeletedFalse(any(), any(), any());
		assertThatThrownBy(() -> achievementRepositoryService.validAchievement("dummy", LocalDate.now(), hasChanged)).isInstanceOf(DataBaseException.class);
	}
	
	@ParameterizedTest
	@CsvSource({"0, false", "1, true"})
	void notFindUniqueAchievement(int count, boolean hasChanged) {
		doReturn(count).when(achievementRepository).countByLotAndDateBetweenAndHasDeletedFalse(any(), any(), any());
		assertThatCode(() -> achievementRepositoryService.validAchievement("dummy", LocalDate.now(), hasChanged)).doesNotThrowAnyException();
	}
}
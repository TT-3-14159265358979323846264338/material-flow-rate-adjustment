package com.example.material_flow_rate_adjustment.authpage;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.material_flow_rate_adjustment.errorhandling.SentenceException;
import com.example.material_flow_rate_adjustment.savedata.historydata.BaseHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.historydata.HistoryEnum;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.BaseSQL;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ChangeDataServiceTest {
	@InjectMocks
	private ChangeDataService changeDataService;
	
	@Mock
	private BaseSQL baseSQL;
	
	@Mock
	private BaseHistorySQL baseHistorySQL;
	
	@ParameterizedTest
	@CsvSource({"base, target, false", "base, base, true", "base, , true", "base, '', true"})
	void existsStringChange(String base, String target, boolean expected) {
		boolean result = changeDataService.isNotChanged(base, target);
		assertThat(result).isEqualTo(expected);
	}
	
	@ParameterizedTest
	@CsvSource({"1, 0, false", "1, 1, true", "1, , true"})
	void existsObjectChange(Integer base, Integer target, boolean expected) {
		boolean result = changeDataService.isNotChanged(base, target);
		assertThat(result).isEqualTo(expected);
	}
	
	@Test
	void setTarget() {
		doReturn(0).when(baseSQL).getId();
		doNothing().when(baseHistorySQL).setTargetId(0);
		changeDataService.setTargetId(baseSQL, baseHistorySQL);
		verify(baseHistorySQL).setTargetId(0);
	}
	
	@ParameterizedTest
	@CsvSource({"1, 1", ", 0"})
	void runMethod(Integer id, int expected) {
		doReturn(id).when(baseHistorySQL).getTargetId();
		Runnable method = mock(Runnable.class);
		changeDataService.notNullMethod(baseHistorySQL, method);
		verify(method, times(expected)).run();
	}
	
	@Test
	void changeData() {
		HandleData handle = createHandleData();
		doReturn(1).when(baseHistorySQL).getTargetId();
		changeDataService.changeData(handle.account, baseSQL, handle.mainRepository, baseHistorySQL, handle.historyRepository);
		assertHandle(handle, HistoryEnum.CHANGE);
	}
	
	@Test
	void notChangeData() {
		doReturn(null).when(baseHistorySQL).getTargetId();
		assertThatThrownBy(() -> 
			changeDataService.changeData(null, null, null, baseHistorySQL, null)
		).isInstanceOf(SentenceException.class);
	}
	
	@Test
	void deleteData() {
		HandleData handle = createHandleData();
		ArgumentCaptor<Boolean> deleteCaptor = ArgumentCaptor.forClass(Boolean.class);
		doNothing().when(baseSQL).setHasDeleted(deleteCaptor.capture());
		doNothing().when(baseHistorySQL).setHasDeletedNew(deleteCaptor.capture());
		ArgumentCaptor<Integer> idCaptor = ArgumentCaptor.forClass(Integer.class);
		doNothing().when(baseHistorySQL).setTargetId(idCaptor.capture());
		doReturn(10).when(baseSQL).getId();
		changeDataService.deleteData(handle.account, baseSQL, handle.mainRepository, baseHistorySQL, handle.historyRepository);
		assertThat(deleteCaptor.getAllValues())
			.hasSize(2)
			.containsOnly(true);
		assertThat(idCaptor.getValue()).isEqualTo(10);
		assertHandle(handle, HistoryEnum.DELETE);
	}
	
	record HandleData(AccountSQL account, 
			JpaRepository<BaseSQL, Integer> mainRepository, 
			JpaRepository<BaseHistorySQL, Integer> historyRepository,
			ArgumentCaptor<String> actionNameCaptor, 
			ArgumentCaptor<Integer> actionIdCaptor,
			ArgumentCaptor<String> actionUserCaptor) {}
	
	HandleData createHandleData() {
		AccountSQL account = AccountSQL.builder().id(1).displayedUser("dummy").build();
		@SuppressWarnings("unchecked")
		JpaRepository<BaseSQL, Integer> mainRepository = mock(JpaRepository.class);
		@SuppressWarnings("unchecked")
		JpaRepository<BaseHistorySQL, Integer> historyRepository = mock(JpaRepository.class);
		ArgumentCaptor<String> actionNameCaptor = ArgumentCaptor.forClass(String.class);
		doNothing().when(baseHistorySQL).setAction(actionNameCaptor.capture());
		ArgumentCaptor<Integer> actionIdCaptor = ArgumentCaptor.forClass(Integer.class);
		doNothing().when(baseHistorySQL).setActionId(actionIdCaptor.capture());
		ArgumentCaptor<String> actionUserCaptor = ArgumentCaptor.forClass(String.class);
		doNothing().when(baseHistorySQL).setActionUser(actionUserCaptor.capture());
		return new HandleData(account, mainRepository, historyRepository, actionNameCaptor, actionIdCaptor, actionUserCaptor);
	}
	
	void assertHandle(HandleData handle, HistoryEnum historyEnum) {
		verify(handle.mainRepository).save(any());
		assertThat(handle.actionNameCaptor.getValue()).isEqualTo(historyEnum.name());
		assertThat(handle.actionIdCaptor.getValue()).isEqualTo(handle.account.getId());
		assertThat(handle.actionUserCaptor.getValue()).isEqualTo(handle.account.getDisplayedUser());
		verify(handle.historyRepository).save(any());
	}
}
package com.example.material_flow_rate_adjustment.authpage.adminpage.newmaterial;

import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.example.material_flow_rate_adjustment.authpage.MaterialRepositoryService;
import com.example.material_flow_rate_adjustment.commontest.BaseSingleCorrectServiceTest;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.errorhandling.SentenceException;
import com.example.material_flow_rate_adjustment.savedata.historydata.HistoryEnum;
import com.example.material_flow_rate_adjustment.savedata.historydata.MaterialHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.MaterialHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;
import com.example.material_flow_rate_adjustment.scheduledtask.CreateAllDefaultCalendar;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NewMaterialServiceTest extends BaseSingleCorrectServiceTest<MaterialSQL, MaterialRepository, MaterialHistorySQL, MaterialHistoryRepository>{
	private static final String DUMMY_MATERIAL_NAME = "NN";
	private static final String DUMMY_DESTINATION = "ND";
	private static final BigDecimal DUMMY_BASE = new BigDecimal("20.05");
	private static final String DUMMY_UNIT = "NU";
	
	@Mock
	private MaterialRepository materialRepository;
	
	@Mock
	private MaterialHistoryRepository materialHistoryRepository;
	
	@Mock
	private CreateAllDefaultCalendar createAllDefaultCalendar;
	
	@Mock
	private MaterialRepositoryService materialRepositoryService;
	
	@InjectMocks
	private NewMaterialService newMaterialService;
	
	@Override
	protected MaterialRepository mainRepository() {
		return materialRepository;
	}

	@Override
	protected MaterialHistoryRepository historyRepository() {
		return materialHistoryRepository;
	}
	
	@Test
	void notCorrectMaterial() {
		doThrow(new SentenceException("dummy")).when(materialRepositoryService).validMaterial(DUMMY_MATERIAL_NAME, DUMMY_DESTINATION, false);
		assertNotChange(() -> newMaterialService.newMaterial(newMaterial(), DUMMY_LOGIN_ID));
	}
	
	NewMaterial newMaterial() {
		return new NewMaterial(DUMMY_MATERIAL_NAME, DUMMY_DESTINATION, DUMMY_BASE, DUMMY_UNIT);
	}
	
	@Test
	void correctMaterial() {
		doNothing().when(materialRepositoryService).validMaterial(any(), any(), anyBoolean());
		doNothing().when(createAllDefaultCalendar).createCalendar(any(), any());
		MaterialSQL expectedMain = expectedMain();
		String result = newMaterialService.newMaterial(newMaterial(), DUMMY_LOGIN_ID);
		assertComment(result);
		assertCaptor(expectedMain, expectedHistory());
		verify(createAllDefaultCalendar).createCalendar(expectedMain, defaultAccount());
	}
	
	MaterialSQL expectedMain() {
		return MaterialSQL.builder()
				.name(DUMMY_MATERIAL_NAME)
				.destination(DUMMY_DESTINATION)
				.base(DUMMY_BASE)
				.unit(DUMMY_UNIT)
				.hasDeleted(false)
				.build();
	}
	
	MaterialHistorySQL expectedHistory() {
		return MaterialHistorySQL.builder()
				.newName(DUMMY_MATERIAL_NAME)
				.newDestination(DUMMY_DESTINATION)
				.newBase(DUMMY_BASE)
				.newUnit(DUMMY_UNIT)
				.action(HistoryEnum.CREATE.name())
				.actionId(ACCOUNT_ID)
				.actionUser(DefaultAccount.DUMMY_0.getDisplayedUser())
				.hasDeletedNew(false)
				.build();
	}
}
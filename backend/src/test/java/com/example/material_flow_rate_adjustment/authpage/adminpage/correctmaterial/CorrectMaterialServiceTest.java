package com.example.material_flow_rate_adjustment.authpage.adminpage.correctmaterial;

import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.material_flow_rate_adjustment.authpage.MaterialRepositoryService;
import com.example.material_flow_rate_adjustment.commontest.BaseSingleCorrectServiceTest;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterial;
import com.example.material_flow_rate_adjustment.savedata.historydata.HistoryEnum;
import com.example.material_flow_rate_adjustment.savedata.historydata.MaterialHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.MaterialHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CorrectMaterialServiceTest extends BaseSingleCorrectServiceTest<MaterialSQL, MaterialRepository, MaterialHistorySQL, MaterialHistoryRepository>{
	private static final String DUMMY_MATERIAL_NAME = "NN";
	private static final String DUMMY_DESTINATION = "ND";
	private static final BigDecimal DUMMY_BASE = new BigDecimal("20.05");
	private static final String DUMMY_UNIT = "NU";
	
	@Mock
	private MaterialRepository materialRepository;
	
	@Mock
	private MaterialHistoryRepository materialHistoryRepository;
	
	@Mock
	private MaterialRepositoryService materialRepositoryService;
	
	@InjectMocks
	private CorrectMaterialService correctMaterialService;
	
	@Override
	protected MaterialRepository mainRepository() {
		return materialRepository;
	}

	@Override
	protected MaterialHistoryRepository historyRepository() {
		return materialHistoryRepository;
	}
	
	@ParameterizedTest
	@MethodSource("notCorrectSource")
	void notCorrectMaterial(MaterialSQL material, CorrectMaterialRecord data) {
		doReturn(material).when(materialRepositoryService).getMaterialSQL(0);
		assertNotChange(() -> correctMaterialService.correctMaterial(0, data, DUMMY_LOGIN_ID));
	}
	
	static Stream<Arguments> notCorrectSource(){
		return Stream.of(
				Arguments.of(defaultMaterial(DefaultMaterial.DUMMY_0), nullNotChangeRecord()),
				Arguments.of(defaultMaterial(DefaultMaterial.DUMMY_0), brankNotChangeRecord()),
				Arguments.of(defaultMaterial(DefaultMaterial.DUMMY_1), sameDataNotChangeRecord()));
	}
	
	static CorrectMaterialRecord nullNotChangeRecord() {
		return new CorrectMaterialRecord(null, null, null, null, false);
	}
	
	static CorrectMaterialRecord brankNotChangeRecord() {
		return new CorrectMaterialRecord("", "", null, "", false);
	}
	
	static CorrectMaterialRecord sameDataNotChangeRecord() {
		return new CorrectMaterialRecord(DefaultMaterial.DUMMY_1.getName(), 
				DefaultMaterial.DUMMY_1.getDestination(), 
				DefaultMaterial.DUMMY_1.getBase(), 
				DefaultMaterial.DUMMY_1.getUnit(), 
				false);
	}
	
	@ParameterizedTest
	@MethodSource("correctSource")
	void correctMaterial(MaterialSQL material, CorrectMaterialRecord data, MaterialSQL expectedMain, MaterialHistorySQL expectedHistory) {
		doReturn(material).when(materialRepositoryService).getMaterialSQL(0);
		String result = correctMaterialService.correctMaterial(0, data, DUMMY_LOGIN_ID);
		assertComment(result);
		assertCaptor(expectedMain, expectedHistory);
	}
	
	static Stream<Arguments> correctSource(){
		return Stream.of(
				Arguments.of(defaultMaterial(DefaultMaterial.DUMMY_0), changeRecord(), changeExpectedMain(), changeExpectedHistory()),
				Arguments.of(defaultMaterial(DefaultMaterial.DUMMY_0), deleteRecord(), deleteExpectedMain(), deleteExpectedHistory()),
				Arguments.of(defaultMaterial(DefaultMaterial.DUMMY_1), nullableChangeRecord(), nullableChangeExpectedMain(), nullableChangeExpectedHistory()));
	}
	
	static MaterialSQL defaultMaterial(DefaultMaterial defaultMaterial) {
		MaterialSQL material = defaultMaterial.getSQL();
		ReflectionTestUtils.setField(material, "id", DUMMY_ID);
		return material;
	}
	
	static CorrectMaterialRecord changeRecord() {
		return new CorrectMaterialRecord(DUMMY_MATERIAL_NAME, DUMMY_DESTINATION, DUMMY_BASE, DUMMY_UNIT, false);
	}
	
	static MaterialSQL changeExpectedMain() {
		return MaterialSQL.builder()
				.id(DUMMY_ID)
				.name(DUMMY_MATERIAL_NAME)
				.destination(DUMMY_DESTINATION)
				.base(DUMMY_BASE)
				.unit(DUMMY_UNIT)
				.hasDeleted(false)
				.build();
	}
	
	static MaterialHistorySQL changeExpectedHistory() {
		DefaultMaterial defaultMaterial = DefaultMaterial.DUMMY_0;
		MaterialSQL correctMatterial = changeExpectedMain();
		return MaterialHistorySQL.builder()
				.oldName(defaultMaterial.getName())
				.newName(correctMatterial.getName())
				.oldDestination(defaultMaterial.getDestination())
				.newDestination(correctMatterial.getDestination())
				.oldBase(defaultMaterial.getBase())
				.newBase(correctMatterial.getBase())
				.oldUnit(defaultMaterial.getUnit())
				.newUnit(correctMatterial.getUnit())
				.targetId(correctMatterial.getId())
				.hasDeletedOld(defaultMaterial.isHasDeleted())
				.action(HistoryEnum.CHANGE.name())
				.actionId(ACCOUNT_ID)
				.actionUser(DUMMY_ACCOUNT.getDisplayedUser())
				.build();
	}
	
	static CorrectMaterialRecord deleteRecord() {
		return new CorrectMaterialRecord(DUMMY_MATERIAL_NAME, DUMMY_DESTINATION, DUMMY_BASE, DUMMY_UNIT, true);
	}
	
	static MaterialSQL deleteExpectedMain() {
		return MaterialSQL.builder()
				.id(DUMMY_ID)
				.name(DefaultMaterial.DUMMY_0.getName())
				.destination(DefaultMaterial.DUMMY_0.getDestination())
				.base(DefaultMaterial.DUMMY_0.getBase())
				.unit(DefaultMaterial.DUMMY_0.getUnit())
				.hasDeleted(true)
				.build();
	}
	
	static MaterialHistorySQL deleteExpectedHistory() {
		DefaultMaterial defaultMaterial = DefaultMaterial.DUMMY_0;
		return MaterialHistorySQL.builder()
				.oldName(defaultMaterial.getName())
				.oldDestination(defaultMaterial.getDestination())
				.oldBase(defaultMaterial.getBase())
				.oldUnit(defaultMaterial.getUnit())
				.targetId(DUMMY_ID)
				.hasDeletedOld(false)
				.hasDeletedNew(true)
				.action(HistoryEnum.DELETE.name())
				.actionId(ACCOUNT_ID)
				.actionUser(DUMMY_ACCOUNT.getDisplayedUser())
				.build();
	}
	
	static CorrectMaterialRecord nullableChangeRecord() {
		return new CorrectMaterialRecord(null, null, null, null, false);
	}
	
	static MaterialSQL nullableChangeExpectedMain() {
		return MaterialSQL.builder()
				.id(DUMMY_ID)
				.name(DefaultMaterial.DUMMY_1.getName())
				.destination(DefaultMaterial.DUMMY_1.getDestination())
				.base(null)
				.unit(DefaultMaterial.DUMMY_1.getUnit())
				.hasDeleted(false)
				.build();
	}
	
	static MaterialHistorySQL nullableChangeExpectedHistory() {
		DefaultMaterial defaultMaterial = DefaultMaterial.DUMMY_1;
		MaterialSQL correctMatterial = nullableChangeExpectedMain();
		return MaterialHistorySQL.builder()
				.oldName(defaultMaterial.getName())
				.oldDestination(defaultMaterial.getDestination())
				.oldBase(defaultMaterial.getBase())
				.newBase(correctMatterial.getBase())
				.oldUnit(defaultMaterial.getUnit())
				.targetId(correctMatterial.getId())
				.hasDeletedOld(defaultMaterial.isHasDeleted())
				.action(HistoryEnum.CHANGE.name())
				.actionId(ACCOUNT_ID)
				.actionUser(DUMMY_ACCOUNT.getDisplayedUser())
				.build();
	}
}
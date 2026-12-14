package com.example.material_flow_rate_adjustment.authpage.adminpage.getMaterial;

import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import com.example.material_flow_rate_adjustment.authpage.OrderSortEnum;
import com.example.material_flow_rate_adjustment.authpage.adminpage.getMaterial.GetMaterialService.Material;
import com.example.material_flow_rate_adjustment.commontest.BaseGetServiceTest;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterial;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;

@ExtendWith(MockitoExtension.class)
class GetMaterialServiceTest extends BaseGetServiceTest{
	@Mock
	private MaterialRepository materialRepository;
	
	@InjectMocks
	private GetMaterialService getMaterialService;
	
	private List<MaterialSQL> material;
	
	@BeforeEach
	void setUp() {
		material = addId(DefaultMaterial.DUMMY_0.getSQL(), DefaultMaterial.DUMMY_1.getSQL());
	}
	
	@Test
	void getSortMaterial() {
		doReturn(material).when(materialRepository).findByHasDeletedFalse(sortCaptor.capture());
		List<Material> result = getMaterialService.getSortMaterial(defaultGetMaterialRecord());
		assertRecord(result, expectedMaterial(material));
		assertSortCaptor(expectedSort());
	}
	
	GetMaterialRecord defaultGetMaterialRecord() {
		return new GetMaterialRecord(OrderSortEnum.ASCENDING, MaterialSortEnum.ID);
	}
	
	Sort expectedSort() {
		return MaterialSortEnum.ID.getMaterialSort(OrderSortEnum.ASCENDING);
	}
	
	@Test
	void getMaterial() {
		doReturn(material).when(materialRepository).findByHasDeletedFalse();
		List<Material> result = getMaterialService.getMaterial();
		assertRecord(result, expectedMaterial(material));
	}
	
	List<Material> expectedMaterial(List<MaterialSQL> material){
		return material.stream().map(this::createMaterial).toList();
	}
	
	Material createMaterial(MaterialSQL material) {
		return new Material(
				material.getId(), 
				material.getName(), 
				material.getDestination(), 
				material.getBase(), 
				material.getUnit());
	}
}
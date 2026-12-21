package com.example.material_flow_rate_adjustment.commontest;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.material_flow_rate_adjustment.savedata.historydata.BaseHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.BaseSQL;

public abstract class BaseListCorrectServiceTest
<MainEntity extends BaseSQL, MainRepository extends JpaRepository<MainEntity, Integer>, 
HistoryEntity extends BaseHistorySQL, HistoryRepository extends JpaRepository<HistoryEntity, Integer>> 
extends BaseCorrectServiceTest<MainRepository, HistoryRepository>{
	@Captor
	protected ArgumentCaptor<List<MainEntity>> saveMainCaptor;
	
	@Captor
	protected ArgumentCaptor<List<HistoryEntity>> saveHistoryCaptor;
	
	@Override
	@BeforeEach
	protected void setUp() {
		doReturn(null).when(mainRepository()).saveAll(saveMainCaptor.capture());
		doReturn(null).when(historyRepository()).saveAll(saveHistoryCaptor.capture());
		super.setUp();
	}
	
	protected void assertCaptor(List<MainEntity> expectedMain, List<HistoryEntity> expectedHistory) {
		assertThat(saveMainCaptor.getValue())
			.usingRecursiveComparison()
			.ignoringCollectionOrder()
			.ignoringFields("updatedDate", "createdDate")
			.withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
			.isEqualTo(expectedMain);
		assertThat(saveHistoryCaptor.getValue())
			.usingRecursiveComparison()
			.ignoringCollectionOrder()
			.ignoringFields("id", "createdDate")
			.withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
			.isEqualTo(expectedHistory);
	}
}
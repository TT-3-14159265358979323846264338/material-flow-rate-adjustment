package com.example.material_flow_rate_adjustment.commontest;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Spy;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.material_flow_rate_adjustment.authpage.ChangeDataService;
import com.example.material_flow_rate_adjustment.savedata.historydata.BaseHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.BaseSQL;

public abstract class BaseServiceTest
<MainEntity extends BaseSQL, MainRepository extends JpaRepository<MainEntity, Integer>, 
HistoryEntity extends BaseHistorySQL, HistoryRepository extends JpaRepository<HistoryEntity, Integer>> {
	protected abstract MainRepository mainRepository();
	protected abstract HistoryRepository historyRepository();
	
	@Captor
	protected ArgumentCaptor<MainEntity> saveMainCaptor;
	
	@Captor
	protected ArgumentCaptor<HistoryEntity> saveHistoryCaptor;
	
	@Spy
	protected ChangeDataService changeDataService;
	
	@BeforeEach
	protected void setUp() {
		doReturn(null).when(mainRepository()).save(saveMainCaptor.capture());
		doReturn(null).when(historyRepository()).save(saveHistoryCaptor.capture());
	}
	
	protected void assertComment(String resultComment) {
		assertThat(resultComment).isNotNull();
	}
	
	protected void assertCaptor(MainEntity expectedMain, HistoryEntity expectedHistory) {
		assertThat(saveMainCaptor.getValue())
			.usingRecursiveComparison()
			.ignoringFields("updatedDate", "createdDate")
			.withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
			.isEqualTo(expectedMain);
		assertThat(saveHistoryCaptor.getValue())
			.usingRecursiveComparison()
			.ignoringFields("id", "createdDate")
			.withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
			.isEqualTo(expectedHistory);
	}
}
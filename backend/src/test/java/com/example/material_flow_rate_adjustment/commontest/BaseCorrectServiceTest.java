package com.example.material_flow_rate_adjustment.commontest;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.material_flow_rate_adjustment.authpage.AccountRepositoryService;
import com.example.material_flow_rate_adjustment.authpage.ChangeDataService;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.errorhandling.SentenceException;
import com.example.material_flow_rate_adjustment.savedata.historydata.BaseHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.BaseSQL;

public abstract class BaseCorrectServiceTest
<MainEntity extends BaseSQL, MainRepository extends JpaRepository<MainEntity, Integer>, 
HistoryEntity extends BaseHistorySQL, HistoryRepository extends JpaRepository<HistoryEntity, Integer>> {
	protected static final DefaultAccount DUMMY_ACCOUNT = DefaultAccount.DUMMY_0;
	protected static final String DUMMY_LOGIN_ID = "3";
	protected static final int ACCOUNT_ID = 10;
	protected static final int DUMMY_ID = 5;
	//これに@Mockつけても@InjectMocksで注入できないので、abstractで代用
	protected abstract MainRepository mainRepository();
	protected abstract HistoryRepository historyRepository();
	
	@Mock
	protected AccountRepositoryService accountRepositoryService;
	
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
		doReturn(defaultAccount()).when(accountRepositoryService).getAccountSQL(DUMMY_LOGIN_ID);
	}
	
	protected AccountSQL defaultAccount() {
		AccountSQL account = DUMMY_ACCOUNT.getSQL();
		ReflectionTestUtils.setField(account, "id", ACCOUNT_ID);
		return account;
	}
	
	protected void assertNotChange(ThrowingCallable method) {
		assertThatThrownBy(method).isInstanceOf(SentenceException.class);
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
package com.example.material_flow_rate_adjustment.commontest;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.material_flow_rate_adjustment.authpage.AccountRepositoryService;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.savedata.historydata.BaseHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.BaseSQL;

public abstract class BaseCorrectServiceTest
<MainRepository extends JpaRepository<? extends BaseSQL, Integer>, HistoryRepository extends JpaRepository<? extends BaseHistorySQL, Integer>> {
	protected static final DefaultAccount DUMMY_ACCOUNT = DefaultAccount.DUMMY_0;
	protected static final String DUMMY_LOGIN_ID = "3";
	protected static final int ACCOUNT_ID = 10;
	protected static final int DUMMY_ID = 5;
	//これに@Mockつけても@InjectMocksで注入できないので、abstractで代用
	protected abstract MainRepository mainRepository();
	protected abstract HistoryRepository historyRepository();
	
	@Mock
	protected AccountRepositoryService accountRepositoryService;
	
	@BeforeEach
	protected void setUp() {
		doReturn(defaultAccount()).when(accountRepositoryService).getAccountSQL(DUMMY_LOGIN_ID);
	}
	
	protected AccountSQL defaultAccount() {
		AccountSQL account = DUMMY_ACCOUNT.getSQL();
		ReflectionTestUtils.setField(account, "id", ACCOUNT_ID);
		return account;
	}
	
	protected void assertComment(String resultComment) {
		assertThat(resultComment).isNotNull();
	}
}
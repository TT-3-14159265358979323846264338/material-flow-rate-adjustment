package com.example.material_flow_rate_adjustment.authpage.adminpage.newuser;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.material_flow_rate_adjustment.commontest.BaseSingleCorrectServiceTest;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.errorhandling.SentenceException;
import com.example.material_flow_rate_adjustment.savedata.historydata.AccountHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.AccountHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.historydata.HistoryEnum;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NewUserServiceTest extends BaseSingleCorrectServiceTest<AccountSQL, AccountRepository, AccountHistorySQL, AccountHistoryRepository>{
	private static final String DUMMY_LOGIN_USER = "NLU";
	private static final String DUMMY_DISPLAYED_USER = "NDU";
	private static final String DUMMY_PASS = "NP";
	private static final AccountRole DUMMY_ROLE = AccountRole.ADMIN;
	
	@Mock
	private AccountRepository accountRepository;
	
	@Mock
	private AccountHistoryRepository accountHistoryRepository;
	
	@Mock
	private PasswordEncoder passwordEncoder;
	
	@InjectMocks
	private NewUserService newUserService;

	@Override
	protected AccountRepository mainRepository() {
		return accountRepository;
	}

	@Override
	protected AccountHistoryRepository historyRepository() {
		return accountHistoryRepository;
	}
	
	@ParameterizedTest
	@CsvSource({"true, false", "false, true"})
	void notCorrectUser(boolean existsLoginUser, boolean existsDisplayedUser) {
		if(existsLoginUser) {
			doThrow(new SentenceException("dummy")).when(accountRepositoryService).validLoginUser(DUMMY_LOGIN_USER);
		}else {
			doNothing().when(accountRepositoryService).validLoginUser(DUMMY_LOGIN_USER);
		}
		if(existsDisplayedUser) {
			doThrow(new SentenceException("dummy")).when(accountRepositoryService).validDisplayedUser(DUMMY_DISPLAYED_USER);
		}else {
			doNothing().when(accountRepositoryService).validDisplayedUser(DUMMY_DISPLAYED_USER);
		}
		assertNotChange(() -> newUserService.newUser(newUser(), DUMMY_LOGIN_ID));
	}
	
	NewUser newUser() {
		return new NewUser(DUMMY_LOGIN_USER, DUMMY_DISPLAYED_USER, DUMMY_ROLE);
	}
	
	@Test
	void correctUser() {
		doNothing().when(accountRepositoryService).validDisplayedUser(any());
		doNothing().when(accountRepositoryService).validLoginUser(any());
		doReturn(DUMMY_PASS).when(passwordEncoder).encode(DUMMY_LOGIN_USER);
		String result =  newUserService.newUser(newUser(), DUMMY_LOGIN_ID);
		assertComment(result);
		assertCaptor(expectedMain(), expectedHistory());
	}
	
	AccountSQL expectedMain() {
		return AccountSQL.builder()
				.loginUser(DUMMY_LOGIN_USER)
				.displayedUser(DUMMY_DISPLAYED_USER)
				.password(DUMMY_PASS)
				.role(DUMMY_ROLE)
				.hasDeleted(false)
				.build();
	}
	
	AccountHistorySQL expectedHistory() {
		return AccountHistorySQL.builder()
				.newLoginUser(DUMMY_LOGIN_USER)
				.newDisplayedUser(DUMMY_DISPLAYED_USER)
				.newRole(DUMMY_ROLE.name())
				.action(HistoryEnum.CREATE.name())
				.actionId(Integer.parseInt(DUMMY_LOGIN_ID))
				.actionUser(DefaultAccount.DUMMY_0.getDisplayedUser())
				.hasDeletedNew(false)
				.build();
	}
}
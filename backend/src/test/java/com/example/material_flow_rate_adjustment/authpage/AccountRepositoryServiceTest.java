package com.example.material_flow_rate_adjustment.authpage;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.material_flow_rate_adjustment.errorhandling.DataBaseException;
import com.example.material_flow_rate_adjustment.errorhandling.NotFindException;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

@ExtendWith(MockitoExtension.class)
class AccountRepositoryServiceTest {
	@Mock
	private AccountRepository accountRepository;
	
	@InjectMocks
	private AccountRepositoryService accountRepositoryService;
	
	@Test
	void findAccountStringId() {
		AccountSQL account = mock(AccountSQL.class);
		doReturn(Optional.ofNullable(account)).when(accountRepository).findById(0);
		AccountSQL result = accountRepositoryService.getAccountSQL("0");
		assertThat(result).isEqualTo(account);
	}
	
	@Test
	void notFindAccountStringId() {
		doReturn(Optional.empty()).when(accountRepository).findById(any());
		assertThatThrownBy(() -> accountRepositoryService.getAccountSQL("0")).isInstanceOf(NotFindException.class);
	}
	
	@Test
	void findAccountIntegerId() {
		AccountSQL account = mock(AccountSQL.class);
		doReturn(Optional.ofNullable(account)).when(accountRepository).findById(0);
		AccountSQL result = accountRepositoryService.getAccountSQL(0);
		assertThat(result).isEqualTo(account);
	}
	
	@Test
	void notFindAccountIntegerId() {
		doReturn(Optional.empty()).when(accountRepository).findById(any());
		assertThatThrownBy(() -> accountRepositoryService.getAccountSQL(0)).isInstanceOf(NotFindException.class);
	}
	
	@Test
	void findUniqueLoginUser() {
		doReturn(true).when(accountRepository).existsByLoginUserAndHasDeletedFalse(any());
		assertThatThrownBy(() -> accountRepositoryService.validLoginUser("dummy")).isInstanceOf(DataBaseException.class);
	}
	
	@Test
	void notFindUniqueLoginUser() {
		doReturn(false).when(accountRepository).existsByLoginUserAndHasDeletedFalse(any());
		assertThatCode(() -> accountRepositoryService.validLoginUser("dummy")).doesNotThrowAnyException();
	}
	
	@Test
	void findUniqueDisplayedUser() {
		doReturn(true).when(accountRepository).existsByDisplayedUserAndHasDeletedFalse(any());
		assertThatThrownBy(() -> accountRepositoryService.validDisplayedUser("dummy")).isInstanceOf(DataBaseException.class);
	}
	
	@Test
	void notFindUniqueDisplayedUser() {
		doReturn(false).when(accountRepository).existsByDisplayedUserAndHasDeletedFalse(any());
		assertThatCode(() -> accountRepositoryService.validDisplayedUser("dummy")).doesNotThrowAnyException();
	}
}
package com.example.material_flow_rate_adjustment.authpage.commonpage.correctpassword;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.material_flow_rate_adjustment.authpage.AccountRepositoryService;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.errorhandling.DataBaseException;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CorrectPasswordServiceTest {
	@Mock
	private AccountRepository accountRepository;
	
	@Mock
	private PasswordEncoder passwordEncoder;
	
	@Mock
	private AccountRepositoryService accountRepositoryService;
	
	@InjectMocks
	private CorrectPasswordService correctPasswordService;
	
	@BeforeEach
	void setUp() {
		doReturn(DefaultAccount.DUMMY_0.getSQL()).when(accountRepositoryService).getAccountSQL(anyString());
	}
	
	@Test
	void correctPassword() {
		doReturn(true).when(passwordEncoder).matches(any(), any());
		doReturn("dummy").when(passwordEncoder).encode(any());
		ArgumentCaptor<AccountSQL> saveCaptor = ArgumentCaptor.forClass(AccountSQL.class);
		doReturn(null).when(accountRepository).save(saveCaptor.capture());
		correctPasswordService.correctPassword(new NewPass("old_dummy", "new_dummy"), "0");
		assertThat(saveCaptor.getValue()).isEqualTo(expectedAccount());
	}
	
	AccountSQL expectedAccount() {
		AccountSQL account = DefaultAccount.DUMMY_0.getSQL();
		account.setPassword("dummy");
		return account;
	}
	
	@ParameterizedTest
	@MethodSource("notCorrectSource")
	void notCorrectPassword(NewPass newPass, boolean matches) {
		doReturn(matches).when(passwordEncoder).matches(any(), any());
		assertThatThrownBy(() -> correctPasswordService.correctPassword(newPass, "0")).isInstanceOf(DataBaseException.class);
	}
	
	static Stream<Arguments> notCorrectSource(){
		return Stream.of(
				Arguments.of(new NewPass("", "dummy"), true),
				Arguments.of(new NewPass("dummy", ""), true),
				Arguments.of(new NewPass("dummy", "dummy"), false));
	}
}
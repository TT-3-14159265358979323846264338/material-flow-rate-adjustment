package com.example.material_flow_rate_adjustment.logindata;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.example.material_flow_rate_adjustment.commontest.LoggerSetUp;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

@ExtendWith(MockitoExtension.class)
class FindAccountTest extends LoggerSetUp{
	@Mock
	private AccountRepository accountRepository;
	
	@Spy
	private NotFindComponent notFindComponent;
	
	@InjectMocks
	private FindAccount findAccount;
	
	@Override
	protected Class<?> targetClass(){
		return NotFindComponent.class;
	}
	
	@Test
	void findLoadUser() {
		doReturn(defaultAccount()).when(accountRepository).findByLoginUserAndHasDeletedFalse(any());
		UserDetails result = findAccount.loadUserByUsername("dummy");
		assertThat(result)
			.isNotNull()
			.satisfies(detail -> {
				assertThat(detail.getUsername()).isEqualTo("dummy_user");
				assertThat(detail.getPassword()).isEqualTo("dummy_pass");
				assertThat(detail.getAuthorities())
					.extracting(GrantedAuthority::getAuthority)
					.containsExactly("ROLE_ADMIN");
			});
	}
	
	Optional<AccountSQL> defaultAccount(){
		return Optional.of(AccountSQL.builder()
								.loginUser("dummy_user")
								.password("dummy_pass")
								.role(AccountRole.ADMIN)
								.build());
	}
	
	@Test
	void notFindLoadUser() {
		doReturn(Optional.empty()).when(accountRepository).findByLoginUserAndHasDeletedFalse(any());
		assertThatThrownBy(() -> findAccount.loadUserByUsername("dummy")).isInstanceOf(UsernameNotFoundException.class);
		assertNotEmptyErrorLog();
	}
}
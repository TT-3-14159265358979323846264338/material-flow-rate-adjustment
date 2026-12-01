package com.example.material_flow_rate_adjustment.logindata;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.security.Key;
import java.time.Duration;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.material_flow_rate_adjustment.commontest.LoggerSetUp;
import com.example.material_flow_rate_adjustment.logindata.TokenProvider.Token;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.security.Keys;

@ExtendWith(MockitoExtension.class)
class TokenProviderTest extends LoggerSetUp{
	@Mock
	private AccountRepository accountRepository;
	
	@Spy
	private NotFindComponent notFindComponent;
	
	@Spy
	@InjectMocks
	private TokenProvider tokenProvider;
	
	@Mock
	private Authentication authentication;
	
	private Key key;

	@Override
	protected Class<?> targetClass() {
		return NotFindComponent.class;
	}
	
	@Override
	@BeforeEach
	protected void setUp() {
		super.setUp();
		key = Keys.hmacShaKeyFor("dummy_key_dummy_key_dummy_key_dummy_key_dummy_key".getBytes());
		ReflectionTestUtils.setField(tokenProvider, "key", key);
		ReflectionTestUtils.setField(tokenProvider, "period", Duration.ofMinutes(1));
	}
	
	@Test
	void findUserInCreateToken() {
		defaultData();
		Token result = tokenProvider.createToken(authentication);
		assertThat(result)
			.isNotNull()
			.satisfies(token -> {
				assertThat(token.token()).isNotNull();
				assertThat(token.role()).isEqualTo("ADMIN");
			});
	}
	
	void defaultData() {
		doReturn(defaultAccount()).when(accountRepository).findByLoginUserAndHasDeletedFalse(any());
		doReturn("dummy").when(authentication).getName();
	}
	
	Optional<AccountSQL> defaultAccount(){
		return Optional.of(AccountSQL.builder()
								.id(10)
								.role(AccountRole.ADMIN)
								.build());
	}
	
	@Test
	void notFindUserInCreateToken() {
		doReturn(Optional.empty()).when(accountRepository).findByLoginUserAndHasDeletedFalse(any());
		doReturn("dummy").when(authentication).getName();
		assertThatThrownBy(() -> tokenProvider.createToken(authentication)).isInstanceOf(UsernameNotFoundException.class);
		assertNotEmptyErrorLog();
	}
	
	@Test
	void getUser() {
		defaultData();
		String result = tokenProvider.getUser(tokenProvider.createToken(authentication).token());
		assertThat(result).isEqualTo("10");
	}
	
	@Test
	void findRoleInGetRole() {
		String id = "10";
		doReturn(id).when(tokenProvider).getUser(any());
		doReturn(defaultAccount()).when(accountRepository).findById(Integer.parseInt(id));
		String result = tokenProvider.getRole("dummy");
		assertThat(result).isEqualTo("ADMIN");
	}
	
	@Test
	void notFindRoleInGetRole() {
		String id = "10";
		doReturn(id).when(tokenProvider).getUser(any());
		doReturn(Optional.empty()).when(accountRepository).findById(Integer.parseInt(id));
		assertThatThrownBy(() -> tokenProvider.getRole("dummy")).isInstanceOf(UsernameNotFoundException.class);
		assertNotEmptyErrorLog();
	}
	
	@Test
	void completionTokenAnalysis() {
		doReturn(null).when(tokenProvider).getJws(any());
		boolean result = tokenProvider.validateToken("dummy");
		assertThat(result).isTrue();
	}
	
	@Test
	void errorTokenAnalysis() {
		doThrow(new JwtException("dummy")).when(tokenProvider).getJws(any());
		boolean result = tokenProvider.validateToken("dummy");
		assertThat(result).isFalse();
	}
}
package com.example.material_flow_rate_adjustment.logindata;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RequestFilterTest {
	@Mock
	private TokenProvider tokenProvider;
	
	@InjectMocks
	private RequestFilter requestFilter;
	
	@Mock
	private HttpServletRequest request;
	
	@Mock
	private HttpServletResponse response;
	
	@Mock
	private FilterChain filterChain;
	
	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}
	
	@Test
	void validTokenFilterChain() throws Exception{
		doReturn("Bearer dummy").when(request).getHeader(any());
		doReturn(true).when(tokenProvider).validateToken(any());
		doReturn("dummy_user").when(tokenProvider).getUser(any());
		doReturn("dummy_role").when(tokenProvider).getRole(any());
		requestFilter.doFilterInternal(request, response, filterChain);
		assertThat(SecurityContextHolder.getContext().getAuthentication())
			.isNotNull()
			.satisfies(authentication -> {
				assertThat(authentication.getPrincipal()).isEqualTo("dummy_user");
				assertThat(authentication.getCredentials()).isNull();
				assertThat(authentication.getAuthorities())
					.extracting(GrantedAuthority::getAuthority)
					.containsExactly("ROLE_dummy_role");
			});
		verify(filterChain).doFilter(request, response);
	}
	
	@ParameterizedTest
	@CsvSource({"Bearer dummy, false", "'Bearer ', true", "'Bearer    ', true", "`NULL`, true", "dummy, true", "dummy, false"})
	void noTokenFilterChain(String header, boolean validToken) throws Exception{
		doReturn(header).when(request).getHeader(any());
		doReturn(validToken).when(tokenProvider).validateToken(any());
		requestFilter.doFilterInternal(request, response, filterChain);
		assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
		verify(filterChain).doFilter(request, response);
	}
}
package com.example.material_flow_rate_adjustment.logindata;

import static org.assertj.core.api.Assertions.*;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

@SpringBootTest
@ActiveProfiles("test")
class TokenProviderIT {
	@Autowired
	private TokenProvider tokenProvider;
	
	@Value("${jwt.period}")
	private Duration period;
	
	@Test
	void keySet() {
		tokenProvider.init();
		assertThat(ReflectionTestUtils.getField(tokenProvider, "key")).isNotNull();
	}
	
	@Test
	void periodSet() {
		assertThat(ReflectionTestUtils.getField(tokenProvider, "period")).isEqualTo(period);
	}
}
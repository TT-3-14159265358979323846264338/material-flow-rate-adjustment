package com.example.material_flow_rate_adjustment.authpage.adminpage.getuser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.authpage.OrderSortEnum;
import com.example.material_flow_rate_adjustment.authpage.adminpage.getMaterial.MaterialSortEnum;
import com.example.material_flow_rate_adjustment.commontest.BaseGetControllerIT;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class GetUserControllerIT extends BaseGetControllerIT{
	@Test
	@Transactional
	void getSortMaterial() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		//AccountInitializerでADMINが1つ多く作成されているため、isAdminをfalseで弾くとテストコードが分かりやすくなる
		mockMvcPerform(get("/api/user")
						.param("isAdmin", "false")
						.param("isUser", "true")
						.param("isManager", "true")
						.param("order", OrderSortEnum.DESCENDING.name())
						.param("target", MaterialSortEnum.ID.name()),
						2,
						accountIds.get(2),
						accountIds.get(1));
	}
	
	@ParameterizedTest
	@MethodSource("roleSource")
	@Transactional
	void accessRestrictions(int index, AccountRole role) throws Exception {
		setAuthentication(accountIds.get(index), role);
		assertAccessRestrictions(get("/api/user")
									.param("isAdmin", "true")
									.param("isUser", "true")
									.param("isManager", "true")
									.param("order", OrderSortEnum.ASCENDING.name())
									.param("target", MaterialSortEnum.ID.name()));
	}
	
	static Stream<Arguments> roleSource(){
		return Stream.of(Arguments.of(1, AccountRole.USER), Arguments.of(2, AccountRole.MANAGER));
	}
	
	@Test
	@Transactional
	void validBody() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		assertValid(get("/api/user")
						.param("isAdmin", "true")
						.param("isUser", "true")
						.param("isManager", "true")
						.param("order", "")
						.param("target", MaterialSortEnum.ID.name()));
	}
}
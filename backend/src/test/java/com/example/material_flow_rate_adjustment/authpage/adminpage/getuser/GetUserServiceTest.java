package com.example.material_flow_rate_adjustment.authpage.adminpage.getuser;

import static org.mockito.Mockito.*;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import com.example.material_flow_rate_adjustment.authpage.OrderSortEnum;
import com.example.material_flow_rate_adjustment.authpage.adminpage.getuser.GetUserService.Account;
import com.example.material_flow_rate_adjustment.commontest.BaseGetServiceTest;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

@ExtendWith(MockitoExtension.class)
class GetUserServiceTest extends BaseGetServiceTest{
	@Mock
	private AccountRepository accountRepository;
	
	@InjectMocks
	private GetUserService getUserService;
	
	@Captor
	protected ArgumentCaptor<List<AccountRole>> roleCaptor;
	
	private List<AccountSQL> accounts;
	
	@BeforeEach
	void setUp() {
		accounts = addId(DefaultAccount.DUMMY_0.getSQL(), DefaultAccount.DUMMY_2.getSQL(), DefaultAccount.DUMMY_4.getSQL());
	}
	
	@ParameterizedTest
	@MethodSource("userSource")
	void getUser(GetUserRecord getUserRecord, List<AccountRole> expectedRoleCaptor) {
		doReturn(accounts).when(accountRepository).findByRoleInAndHasDeletedFalse(roleCaptor.capture(), sortCaptor.capture());
		List<Account> result = getUserService.getUser(getUserRecord);
		assertRecord(result, expectedAccount());
		assertCaptor(expectedSort());
		assertCaptor(roleCaptor, expectedRoleCaptor);
	}
	
	static Stream<Arguments> userSource(){
		return Stream.of(
				Arguments.of(new GetUserRecord(true, true, true, OrderSortEnum.ASCENDING, UserSortEnum.ID), 
						List.of(AccountRole.ADMIN, AccountRole.USER, AccountRole.MANAGER)),
				Arguments.of(new GetUserRecord(false, true, true, OrderSortEnum.ASCENDING, UserSortEnum.ID), 
						List.of(AccountRole.USER, AccountRole.MANAGER)),
				Arguments.of(new GetUserRecord(true, false, true, OrderSortEnum.ASCENDING, UserSortEnum.ID), 
						List.of(AccountRole.ADMIN, AccountRole.MANAGER)),
				Arguments.of(new GetUserRecord(true, true, false, OrderSortEnum.ASCENDING, UserSortEnum.ID), 
						List.of(AccountRole.ADMIN, AccountRole.USER)),
				Arguments.of(new GetUserRecord(false, false, true, OrderSortEnum.ASCENDING, UserSortEnum.ID), 
						List.of(AccountRole.MANAGER)),
				Arguments.of(new GetUserRecord(false, true, false, OrderSortEnum.ASCENDING, UserSortEnum.ID), 
						List.of(AccountRole.USER)),
				Arguments.of(new GetUserRecord(true, false, false, OrderSortEnum.ASCENDING, UserSortEnum.ID), 
						List.of(AccountRole.ADMIN)),
				Arguments.of(new GetUserRecord(false, false, false, OrderSortEnum.ASCENDING, UserSortEnum.ID), 
						List.of(AccountRole.ADMIN, AccountRole.USER, AccountRole.MANAGER)));
	}
	
	List<Account> expectedAccount() {
		return accounts.stream().map(this::createAccount).toList();
	}
	
	Account createAccount(AccountSQL account) {
		return new Account(account.getId(), account.getLoginUser(), account.getDisplayedUser(), account.getRole());
	}
	
	Sort expectedSort() {
		return UserSortEnum.ID.getUserSort(OrderSortEnum.ASCENDING);
	}
}
package com.example.material_flow_rate_adjustment.authpage.adminpage.correctuser;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.material_flow_rate_adjustment.commontest.BaseSingleCorrectServiceTest;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAccount;
import com.example.material_flow_rate_adjustment.errorhandling.DataBaseException;
import com.example.material_flow_rate_adjustment.savedata.historydata.AccountHistoryRepository;
import com.example.material_flow_rate_adjustment.savedata.historydata.AccountHistorySQL;
import com.example.material_flow_rate_adjustment.savedata.historydata.HistoryEnum;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CorrectUserServiceTest extends BaseSingleCorrectServiceTest<AccountSQL, AccountRepository, AccountHistorySQL, AccountHistoryRepository>{
	private static final String DUMMY_LOGIN_USER = "NLU";
	private static final String DUMMY_DISPLAYED_USER = "NDU";
	
	@Mock
	private AccountRepository accountRepository;
	
	@Mock
	private AccountHistoryRepository accountHistoryRepository;
	
	@InjectMocks
	private CorrectUserService correctUserService;
	
	@Override
	protected AccountRepository mainRepository() {
		return accountRepository;
	}
	
	@Override
	protected AccountHistoryRepository historyRepository() {
		return accountHistoryRepository;
	}
	
	@ParameterizedTest
	@MethodSource("notCorrectSource")
	void notCorrectUser(AccountSQL account, CorrectUserRecord data) {
		doReturn(account).when(accountRepositoryService).getAccountSQL(0);
		assertNotChange(() -> correctUserService.correctUser(0, data, DUMMY_LOGIN_ID));
	}
	
	static Stream<Arguments> notCorrectSource(){
		return Stream.of(
				Arguments.of(loginAccount(), nullNotChangeRecord()),
				Arguments.of(anotherAccount(), nullNotChangeRecord()),
				Arguments.of(loginAccount(), brankNotChangeRecord()),
				Arguments.of(anotherAccount(), brankNotChangeRecord()),
				Arguments.of(loginAccount(), sameDataNotChangeRecord(DefaultAccount.DUMMY_0)),
				Arguments.of(anotherAccount(), sameDataNotChangeRecord(DefaultAccount.DUMMY_1)));
	}
	
	static AccountSQL loginAccount() {
		return staticDefaultAccount(ACCOUNT_ID, DefaultAccount.DUMMY_0);
	}
	
	static AccountSQL anotherAccount() {
		return staticDefaultAccount(DUMMY_ID, DefaultAccount.DUMMY_1);
	}
	
	static AccountSQL staticDefaultAccount(int id, DefaultAccount defaultAccount) {
		AccountSQL account = defaultAccount.getSQL();
		ReflectionTestUtils.setField(account, "id", id);
		return account;
	}
	
	static CorrectUserRecord nullNotChangeRecord() {
		return new CorrectUserRecord(null, null, AccountRole.ADMIN, false);
	}
	
	static CorrectUserRecord brankNotChangeRecord() {
		return new CorrectUserRecord("", "", AccountRole.ADMIN, false);
	}
	
	static CorrectUserRecord sameDataNotChangeRecord(DefaultAccount defaultAccount) {
		return new CorrectUserRecord(defaultAccount.getLoginUser(), defaultAccount.getDisplayedUser(), defaultAccount.getRole(), false);
	}
	
	@ParameterizedTest
	@MethodSource("finalAdmintSource")
	void notCorrectFinalAdmin(CorrectUserRecord data) {
		doReturn(defaultAccount()).when(accountRepositoryService).getAccountSQL(0);
		doReturn((long) 1).when(accountRepository).countByRoleAndHasDeletedFalse(any());
		assertThatThrownBy(() -> correctUserService.correctUser(0, data, DUMMY_LOGIN_ID)).isInstanceOf(DataBaseException.class);
	}
	
	static Stream<Arguments> finalAdmintSource(){
		return Stream.of(
				Arguments.of(correctFinalAdmin()), Arguments.of(deleteFinalAdmin()));
	}
	
	static CorrectUserRecord correctFinalAdmin() {
		return new CorrectUserRecord("", "", AccountRole.USER, false);
	}
	
	static CorrectUserRecord deleteFinalAdmin() {
		return new CorrectUserRecord("", "", AccountRole.USER, true);
	}
	
	@ParameterizedTest
	@MethodSource("correctSource")
	void correctUser(AccountSQL account, CorrectUserRecord data, AccountSQL expectedAccount, AccountHistorySQL expectedHistory, long count) {
		doReturn(account).when(accountRepositoryService).getAccountSQL(0);
		doReturn(count).when(accountRepository).countByRoleAndHasDeletedFalse(AccountRole.ADMIN);
		String result = correctUserService.correctUser(0, data, DUMMY_LOGIN_ID);
		assertComment(result);
		assertCaptor(expectedAccount, expectedHistory);
	}
	
	static Stream<Arguments> correctSource(){
		return Stream.of(
				//ADMIN→変更は、ADMIN個数が1個でそのADMIN自身が権限変更する時以外
				changeArguments(ACCOUNT_ID, DefaultAccount.DUMMY_0, AccountRole.ADMIN, 1),
				changeArguments(ACCOUNT_ID, DefaultAccount.DUMMY_0, AccountRole.ADMIN, 2),
				changeArguments(DUMMY_ID, DefaultAccount.DUMMY_1, AccountRole.ADMIN, 1),
				changeArguments(DUMMY_ID, DefaultAccount.DUMMY_1, AccountRole.ADMIN, 2),
				changeArguments(ACCOUNT_ID, DefaultAccount.DUMMY_0, AccountRole.USER, 2),
				changeArguments(DUMMY_ID, DefaultAccount.DUMMY_1, AccountRole.USER, 1),
				changeArguments(DUMMY_ID, DefaultAccount.DUMMY_1, AccountRole.USER, 2),
				//ADMIN以外→変更は、全て
				changeArguments(DUMMY_ID, DefaultAccount.DUMMY_2, AccountRole.ADMIN, 1),
				changeArguments(DUMMY_ID, DefaultAccount.DUMMY_2, AccountRole.ADMIN, 2),
				changeArguments(DUMMY_ID, DefaultAccount.DUMMY_4, AccountRole.ADMIN, 1),
				changeArguments(DUMMY_ID, DefaultAccount.DUMMY_4, AccountRole.ADMIN, 2),
				//ADMIN→削除は、ADMIN個数が1個でそのADMIN自身を削除する時以外
				deleteArguments(ACCOUNT_ID, DefaultAccount.DUMMY_0, 2),
				deleteArguments(DUMMY_ID, DefaultAccount.DUMMY_1, 1),
				deleteArguments(DUMMY_ID, DefaultAccount.DUMMY_1, 2),
				//ADMIN以外→削除は、全て
				deleteArguments(DUMMY_ID, DefaultAccount.DUMMY_2, 1),
				deleteArguments(DUMMY_ID, DefaultAccount.DUMMY_2, 2),
				deleteArguments(DUMMY_ID, DefaultAccount.DUMMY_4, 1),
				deleteArguments(DUMMY_ID, DefaultAccount.DUMMY_4, 2)
				);
	}
	
	static Arguments changeArguments(int id, DefaultAccount defaultAccount, AccountRole role, long count) {
		return Arguments.of(staticDefaultAccount(id, defaultAccount), 
				changeRecord(role), 
				changeExpectedMain(id, defaultAccount, role), 
				changeExpectedHistory(id, defaultAccount, role),
				count);
	}
	
	static CorrectUserRecord changeRecord(AccountRole role) {
		return new CorrectUserRecord(DUMMY_LOGIN_USER, DUMMY_DISPLAYED_USER, role, false);
	}
	
	static AccountSQL changeExpectedMain(int id, DefaultAccount defaultAccount, AccountRole role) {
		return AccountSQL.builder()
				.id(id)
				.loginUser(DUMMY_LOGIN_USER)
				.displayedUser(DUMMY_DISPLAYED_USER)
				.role(role)
				.password(defaultAccount.getPassword())
				.hasDeleted(false)
				.build();
	}
	
	static AccountHistorySQL changeExpectedHistory(int id, DefaultAccount defaultAccount, AccountRole role) {
		return role.equals(AccountRole.ADMIN) && defaultAccount.getRole().equals(AccountRole.ADMIN)? 
				changeExpectedHistoryExcludeRole(id, defaultAccount, role): 
					changeExpectedHistoryContainRole(id, defaultAccount, role);
	}
	
	static AccountHistorySQL changeExpectedHistoryContainRole(int id, DefaultAccount defaultAccount, AccountRole role) {
		AccountSQL correctAccount =  changeExpectedMain(id, defaultAccount, role);
		return AccountHistorySQL.builder()
				.oldLoginUser(defaultAccount.getLoginUser())
				.newLoginUser(correctAccount.getLoginUser())
				.oldDisplayedUser(defaultAccount.getDisplayedUser())
				.newDisplayedUser(correctAccount.getDisplayedUser())
				.oldRole(defaultAccount.getRole().name())
				.newRole(correctAccount.getRole().name())
				.targetId(correctAccount.getId())
				.hasDeletedOld(defaultAccount.isHasDeleted())
				.action(HistoryEnum.CHANGE.name())
				.actionId(ACCOUNT_ID)
				.actionUser(DUMMY_ACCOUNT.getDisplayedUser())
				.build();
	}
	
	static AccountHistorySQL changeExpectedHistoryExcludeRole(int id, DefaultAccount defaultAccount, AccountRole role) {
		AccountSQL correctAccount =  changeExpectedMain(id, defaultAccount, role);
		return AccountHistorySQL.builder()
				.oldLoginUser(defaultAccount.getLoginUser())
				.newLoginUser(correctAccount.getLoginUser())
				.oldDisplayedUser(defaultAccount.getDisplayedUser())
				.newDisplayedUser(correctAccount.getDisplayedUser())
				.oldRole(defaultAccount.getRole().name())
				.targetId(correctAccount.getId())
				.hasDeletedOld(defaultAccount.isHasDeleted())
				.action(HistoryEnum.CHANGE.name())
				.actionId(ACCOUNT_ID)
				.actionUser(DUMMY_ACCOUNT.getDisplayedUser())
				.build();
	}
	
	static Arguments deleteArguments(int id, DefaultAccount defaultAccount, long count) {
		return Arguments.of(staticDefaultAccount(id, defaultAccount), 
				deleteRecord(), 
				deleteExpectedMain(id, defaultAccount), 
				deleteExpectedHistory(id, defaultAccount),
				count);
	}
	
	static CorrectUserRecord deleteRecord() {
		return new CorrectUserRecord(DUMMY_LOGIN_USER, DUMMY_DISPLAYED_USER, AccountRole.USER, true);
	}
	
	static AccountSQL deleteExpectedMain(int id, DefaultAccount defaultAccount) {
		return AccountSQL.builder()
				.id(id)
				.loginUser(defaultAccount.getLoginUser())
				.displayedUser(defaultAccount.getDisplayedUser())
				.role(defaultAccount.getRole())
				.password(defaultAccount.getPassword())
				.hasDeleted(true)
				.build();
	}
	
	static AccountHistorySQL deleteExpectedHistory(int id, DefaultAccount defaultAccount) {
		return AccountHistorySQL.builder()
				.oldLoginUser(defaultAccount.getLoginUser())
				.oldDisplayedUser(defaultAccount.getDisplayedUser())
				.oldRole(defaultAccount.getRole().name())
				.targetId(id)
				.hasDeletedOld(false)
				.hasDeletedNew(true)
				.action(HistoryEnum.DELETE.name())
				.actionId(ACCOUNT_ID)
				.actionUser(DUMMY_ACCOUNT.getDisplayedUser())
				.build();
	}
}
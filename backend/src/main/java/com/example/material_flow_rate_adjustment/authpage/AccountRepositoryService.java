package com.example.material_flow_rate_adjustment.authpage;

import org.springframework.stereotype.Service;

import com.example.material_flow_rate_adjustment.errorhandling.DataBaseException;
import com.example.material_flow_rate_adjustment.errorhandling.NotFindException;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountRepositoryService {
	private final AccountRepository accountRepository;
	
	public AccountSQL getAccountSQL(String loginUser) {
		return getAccountSQL(Integer.parseInt(loginUser));
	}
	
	public AccountSQL getAccountSQL(int userId) {
		return accountRepository.findById(userId).orElseThrow(() -> new NotFindException("ユーザーが見つかりません"));
	}
	
	public void validLoginUser(String user) {
		if(accountRepository.existsByLoginUserAndHasDeletedFalse(user)) {
			throw new DataBaseException("同名のログインユーザーは登録できません");
		}
	}
	
	public void validDisplayedUser(String user) {
		if(accountRepository.existsByDisplayedUserAndHasDeletedFalse(user)) {
			throw new DataBaseException("同名の表示ユーザーは登録できません");
		}
	}
}
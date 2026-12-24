package com.example.material_flow_rate_adjustment.authpage.commonpage.correctpassword;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.example.material_flow_rate_adjustment.authpage.AccountRepositoryService;
import com.example.material_flow_rate_adjustment.errorhandling.DataBaseException;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountSQL;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CorrectPasswordService {
	private final AccountRepository accountRepository;
	private final PasswordEncoder passwordEncoder;
	private final AccountRepositoryService accountRepositoryService;
	
	@Transactional
	public String correctPassword(NewPass data, String loginUser) {
		AccountSQL account = accountRepositoryService.getAccountSQL(loginUser);
		setPassword(account, data.oldPass(), data.newPass());
		return "パスワードを変更しました";
	}
	
	void setPassword(AccountSQL targetAccount, String oldPass, String newPass) {
		if(StringUtils.hasLength(oldPass) && StringUtils.hasLength(newPass) && passwordEncoder.matches(oldPass, targetAccount.getPassword())) {
			targetAccount.setPassword(passwordEncoder.encode(newPass));
			accountRepository.save(targetAccount);
			return;
		}
		throw new DataBaseException("以前のパスワードが一致しないため、処理を停止しました");
	}
}
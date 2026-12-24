package com.example.material_flow_rate_adjustment.authpage.commonpage.correctpassword;

import jakarta.validation.constraints.NotBlank;

import com.example.material_flow_rate_adjustment.customannotations.ValidPasswordNullable;

record NewPass(
		@NotBlank(message="以前のパスワードは必須入力です")
		@ValidPasswordNullable
		String oldPass, 
		@NotBlank(message="新規のパスワードは必須入力です")
		@ValidPasswordNullable
		String newPass
		) {}
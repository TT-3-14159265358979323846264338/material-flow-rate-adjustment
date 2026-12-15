package com.example.material_flow_rate_adjustment.authpage.adminpage.getuser;

import java.util.stream.Stream;

import org.springframework.data.domain.Sort;

import com.example.material_flow_rate_adjustment.authpage.OrderSortEnum;
import com.example.material_flow_rate_adjustment.commontest.BaseSortTest;

class UserSortEnumTest extends BaseSortTest{
	@Override
	protected Stream<Sort> targetSort(OrderSortEnum order) {
		return Stream.of(UserSortEnum.values()).map(i -> i.getUserSort(order));
	}
}
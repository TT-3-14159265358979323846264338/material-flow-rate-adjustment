package com.example.material_flow_rate_adjustment.authpage.adminpage.getMaterial;

import java.util.stream.Stream;

import org.springframework.data.domain.Sort;

import com.example.material_flow_rate_adjustment.authpage.OrderSortEnum;
import com.example.material_flow_rate_adjustment.commontest.BaseSortTest;

class MaterialSortEnumTest extends BaseSortTest{
	@Override
	protected Stream<Sort> targetSort(OrderSortEnum order) {
		return Stream.of(MaterialSortEnum.values()).map(i -> i.getMaterialSort(order));
	}
}
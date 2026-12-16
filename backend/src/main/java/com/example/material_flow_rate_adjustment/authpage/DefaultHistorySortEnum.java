package com.example.material_flow_rate_adjustment.authpage;

import org.springframework.data.domain.Sort;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum DefaultHistorySortEnum{
	DATE("createdDate");
	
	private final String target;
	
	public Sort getHistorySort(OrderSortEnum order){
		return Sort.by(order.getOrderSort(), target);
	}
}
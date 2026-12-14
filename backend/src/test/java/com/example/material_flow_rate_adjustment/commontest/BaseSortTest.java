package com.example.material_flow_rate_adjustment.commontest;

import static org.assertj.core.api.Assertions.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import com.example.material_flow_rate_adjustment.authpage.OrderSortEnum;

public abstract class BaseSortTest {
	protected abstract Stream<Sort> targetSort(OrderSortEnum order);
	
	@Test
	void sortCondition() {
		Stream.of(OrderSortEnum.values()).forEach(this::assertAllSort);
	}
	
	void assertAllSort(OrderSortEnum order) {
		targetSort(order).forEach(i -> assertSort(i, order));
	}
	
	void assertSort(Sort sort, OrderSortEnum order) {
		assertThat(sort.stream().toList())
			.isNotEmpty()
			.allSatisfy(result -> {
				assertThat(result.getProperty()).isNotBlank();
				assertThat(result.getDirection()).isEqualTo(order.getOrderSort());
			});
	}
}
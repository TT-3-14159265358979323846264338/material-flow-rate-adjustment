package com.example.material_flow_rate_adjustment.commontest;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;

import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.material_flow_rate_adjustment.savedata.maindata.BaseSQL;

public abstract class BaseGetServiceTest {
	@Captor
	protected ArgumentCaptor<Sort> sortCaptor;
	
	protected void assertCaptor(Sort expected) {
		assertCaptor(sortCaptor, expected);
	}
	
	protected <T> void assertCaptor(ArgumentCaptor<T> captor, T expected) {
		assertThat(captor.getValue()).isEqualTo(expected);
	}
	
	@SuppressWarnings("unchecked")
	protected <T extends BaseSQL> List<T> addId(T ...sql){
		List<T> data = List.of(sql);
		for(int i = 0; i < data.size(); i++) {
			addId(data.get(i), i);
		}
		return data;
	}
	
	protected <T extends BaseSQL> T addId(T sql, int id) {
		ReflectionTestUtils.setField(sql, "id", id);
		return sql;
	}
	
	protected <T> void assertRecord(T result, T expected) {
		assertThat(result)
			.usingRecursiveComparison()
			.withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
			.isEqualTo(expected);
	}
}
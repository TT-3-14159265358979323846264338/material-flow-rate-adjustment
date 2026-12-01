package com.example.material_flow_rate_adjustment.commontest;

import jakarta.persistence.EntityManager;

public abstract class BaseManager{
	protected abstract EntityManager entityManager();
	
	protected void clear() {
		entityManager().flush();
		entityManager().clear();
	}
}
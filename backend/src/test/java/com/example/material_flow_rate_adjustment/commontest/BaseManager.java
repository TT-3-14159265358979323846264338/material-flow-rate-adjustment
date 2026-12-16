package com.example.material_flow_rate_adjustment.commontest;

import jakarta.persistence.EntityManager;

import org.springframework.beans.factory.annotation.Autowired;

public abstract class BaseManager{
	@Autowired
	protected EntityManager entityManager;
	
	protected void clear() {
		entityManager.flush();
		entityManager.clear();
	}
}
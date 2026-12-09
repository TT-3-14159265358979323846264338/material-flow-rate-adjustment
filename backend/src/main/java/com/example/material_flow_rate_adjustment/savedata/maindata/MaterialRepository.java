package com.example.material_flow_rate_adjustment.savedata.maindata;

import org.springframework.stereotype.Repository;

@Repository
public interface MaterialRepository extends BaseJpaRepository<MaterialSQL, Integer>{
	int countByNameAndDestinationAndHasDeletedFalse(String name, String destination);
}
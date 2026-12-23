package com.example.material_flow_rate_adjustment.authpage.commonpage.getAchievement;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.example.material_flow_rate_adjustment.commontest.BaseControllerIT;
import com.example.material_flow_rate_adjustment.defaulttestdata.BaseSQLJoinColumn;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultAchievement;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultMaterial;
import com.example.material_flow_rate_adjustment.defaulttestdata.DefaultPlan;
import com.example.material_flow_rate_adjustment.savedata.maindata.AccountRole;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.AchievementSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MaterialSQL;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanRepository;
import com.example.material_flow_rate_adjustment.savedata.maindata.MonthPlanSQL;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class GetAchievementControllerIT extends BaseControllerIT{
	@Autowired
	private MaterialRepository materialRepository;
	
	@Autowired
	private MonthPlanRepository monthPlanRepository;
	
	@Autowired
	private AchievementRepository achievementRepository;
	
	int planId;
	List<Integer> achievementIds;
	
	@Override
	@BeforeEach
	protected void setUp() {
		super.setUp();
		MaterialSQL material = materialRepository.save(DefaultMaterial.DUMMY_1.getSQL());
		MonthPlanSQL plan = monthPlanRepository.save(DefaultPlan.DUMMY_0.getSQL(material));
		List<AchievementSQL> achievements = achievementRepository.saveAll(BaseSQLJoinColumn.getSQLList(plan, DefaultAchievement.values()));
		clear();
		planId = plan.getId();
		achievementIds = achievements.stream().filter(i -> !i.getHasDeleted()).map(AchievementSQL::getId).toList();
	}
	
	@Test
	@Transactional
	void getAchievement() throws Exception {
		setAuthentication(accountIds.get(0), AccountRole.ADMIN);
		mockMvc.perform(get("/api/achievement/" + planId))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.passed").value(expectedPassed()))
			.andExpect(jsonPath("$.uninspection").value(expectedUninspection()))
			.andExpect(jsonPath("$.allAchievement[0].id").value(achievementIds.getFirst()))
			.andExpect(jsonPath("$.allAchievement[-1].id").value(achievementIds.getLast()))
			.andExpect(jsonPath("$.schedule[0].date").value(expectedMinSchedule()))
			.andExpect(jsonPath("$.schedule[-1].date").value(expectedMaxSchedule()))
			.andExpect(jsonPath("$.unit").value("Lot"));
	}
	
	double expectedPassed() {
		return DefaultAchievement.DUMMY_0.getFlow().add(DefaultAchievement.DUMMY_1.getFlow()).doubleValue();
	}
	
	double expectedUninspection() {
		return DefaultAchievement.DUMMY_4.getFlow().add(DefaultAchievement.DUMMY_5.getFlow()).doubleValue();
	}
	
	String expectedMinSchedule() {
		return expectedYearMonth().atDay(1).toString();
	}
	
	String expectedMaxSchedule() {
		return expectedYearMonth().atDay(maxDay()).toString();
	}
	
	int maxDay() {
		return DefaultPlan.DUMMY_0.getFlow()
				.subtract(DefaultPlan.DUMMY_0.getAchievement())
				.divide(DefaultMaterial.DUMMY_1.getBase(), 0, RoundingMode.CEILING)
				.intValue();
	}
	
	YearMonth expectedYearMonth() {
		return DefaultPlan.DUMMY_0.getYearMonth();
	}
}
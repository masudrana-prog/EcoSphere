package com.ecosphere.repository;
import com.ecosphere.entity.CarbonBudget; import org.springframework.data.jpa.repository.JpaRepository;

public interface CarbonBudgetRepo extends JpaRepository<CarbonBudget,Long>{}

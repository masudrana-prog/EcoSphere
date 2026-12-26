package com.ecosphere.repository;
import com.ecosphere.entity.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;

public interface GrowthUpdateRepo extends JpaRepository<GrowthUpdate,Long>{
    List<GrowthUpdate> findByPlantationIdOrderByCreatedAtDesc(Long plantationId);
}

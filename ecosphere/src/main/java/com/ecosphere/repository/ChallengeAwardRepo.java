package com.ecosphere.repository;
import com.ecosphere.entity.ChallengeAward; import org.springframework.data.jpa.repository.JpaRepository;

public interface ChallengeAwardRepo extends JpaRepository<ChallengeAward,Long>{
    boolean existsByUserIdAndPeriodAndCode(Long userId,String period,String code);
}
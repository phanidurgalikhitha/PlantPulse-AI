package com.plantpulse.backend.repository;
import com.plantpulse.backend.entity.Risk;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RiskRepository extends JpaRepository<Risk, Long> {
    Optional<Risk> findByReferenceId(String referenceId);
}

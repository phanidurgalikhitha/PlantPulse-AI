package com.plantpulse.backend.repository;
import com.plantpulse.backend.entity.ProductionLine;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductionLineRepository extends JpaRepository<ProductionLine, Long> {
    Optional<ProductionLine> findByCode(String code);
}

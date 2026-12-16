package com.plantpulse.backend.repository;
import com.plantpulse.backend.entity.ProductionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductionRecordRepository extends JpaRepository<ProductionRecord, Long> {}

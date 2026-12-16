package com.plantpulse.backend.repository;
import com.plantpulse.backend.entity.QualityRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QualityRecordRepository extends JpaRepository<QualityRecord, Long> {
    @Query("select qualityRecord from QualityRecord qualityRecord left join fetch qualityRecord.productionLine")
    List<QualityRecord> findAllWithProductionLine();
}

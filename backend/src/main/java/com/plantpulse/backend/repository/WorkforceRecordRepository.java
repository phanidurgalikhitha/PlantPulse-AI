package com.plantpulse.backend.repository;
import com.plantpulse.backend.entity.WorkforceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WorkforceRecordRepository extends JpaRepository<WorkforceRecord, Long> {
    @Query("select workforceRecord from WorkforceRecord workforceRecord left join fetch workforceRecord.productionLine")
    List<WorkforceRecord> findAllWithProductionLine();
}

package com.plantpulse.backend.repository;
import com.plantpulse.backend.entity.Alert;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AlertRepository extends JpaRepository<Alert, Long> {
    Optional<Alert> findByExternalId(String externalId);
}

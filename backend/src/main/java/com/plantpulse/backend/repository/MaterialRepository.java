package com.plantpulse.backend.repository;
import com.plantpulse.backend.entity.Material;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MaterialRepository extends JpaRepository<Material, Long> {
    Optional<Material> findBySku(String sku);
}

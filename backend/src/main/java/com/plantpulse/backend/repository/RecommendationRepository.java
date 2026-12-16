package com.plantpulse.backend.repository;
import com.plantpulse.backend.entity.Recommendation;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    Optional<Recommendation> findByTitle(String title);
}

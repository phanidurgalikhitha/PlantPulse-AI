package com.plantpulse.backend.repository;
import com.plantpulse.backend.entity.Machine;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MachineRepository extends JpaRepository<Machine, Long> {
    Optional<Machine> findByCode(String code);
}

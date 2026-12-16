package com.plantpulse.backend.repository;
import com.plantpulse.backend.entity.CustomerOrder;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    Optional<CustomerOrder> findByOrderNumber(String orderNumber);

    @Query("select customerOrder from CustomerOrder customerOrder left join fetch customerOrder.productionLine")
    List<CustomerOrder> findAllWithProductionLine();
}

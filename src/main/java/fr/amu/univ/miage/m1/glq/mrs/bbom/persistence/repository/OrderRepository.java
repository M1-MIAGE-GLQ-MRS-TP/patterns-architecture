package fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.repository;

import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repository interface for Order persistence.
 */
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByOrderByIdDesc();
}


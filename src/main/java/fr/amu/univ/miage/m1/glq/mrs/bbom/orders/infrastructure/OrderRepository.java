package fr.amu.univ.miage.m1.glq.mrs.bbom.orders.infrastructure;

import fr.amu.univ.miage.m1.glq.mrs.bbom.orders.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByOrderByIdDesc();
}



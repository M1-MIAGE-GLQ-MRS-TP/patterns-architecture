package fr.amu.univ.miage.m1.glq.mrs.bbom.order.infrastructure.persistence;

import fr.amu.univ.miage.m1.glq.mrs.bbom.order.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findAllByOrderByIdDesc();
}


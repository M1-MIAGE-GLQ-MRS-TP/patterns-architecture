package fr.amu.univ.miage.m1.glq.mrs.bbom.infrastructure.persistence.repository;

import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByOrderByIdDesc();
}



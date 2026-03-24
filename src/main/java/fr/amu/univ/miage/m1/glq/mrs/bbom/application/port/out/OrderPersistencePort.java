package fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.out;

import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderPersistencePort {

    List<Order> findAllByOrderByIdDesc();

    Optional<Order> findById(Long id);

    Order save(Order order);
}


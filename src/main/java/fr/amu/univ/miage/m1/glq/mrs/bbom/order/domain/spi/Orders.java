package fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.spi;

import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.Order;

import java.util.List;
import java.util.Optional;

public interface Orders {

    List<Order> findAllByOrderByIdDesc();

    Optional<Order> findById(Long id);

    Order save(Order order);
}


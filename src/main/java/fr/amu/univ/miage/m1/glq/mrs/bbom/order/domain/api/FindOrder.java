package fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api;

import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.Order;

import java.util.Optional;

@FunctionalInterface
public interface FindOrder {

    Optional<Order> findById(Long id);
}


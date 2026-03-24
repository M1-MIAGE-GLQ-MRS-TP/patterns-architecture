package fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api;

import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.Order;

import java.util.List;

@FunctionalInterface
public interface SaveOrder {

    Order save(Long id, String action, List<Long> productIds, List<Integer> quantities);
}


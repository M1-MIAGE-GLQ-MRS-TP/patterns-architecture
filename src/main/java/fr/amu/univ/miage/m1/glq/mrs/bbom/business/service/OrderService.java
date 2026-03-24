package fr.amu.univ.miage.m1.glq.mrs.bbom.business.service;

import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.Order;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Order business logic.
 */
public interface OrderService {

	List<Order> findAll();

	Optional<Order> findById(Long id);

	Order createDraft();

	Order saveOrder(Long orderId, List<Long> productIds, List<Integer> quantities);

	Order validateOrder(Long orderId);

	Order saveAndValidateOrder(Long orderId, List<Long> productIds, List<Integer> quantities);
}



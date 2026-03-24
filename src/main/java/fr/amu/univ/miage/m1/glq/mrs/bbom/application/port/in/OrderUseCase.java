package fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.in;

import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderUseCase {

    List<Order> listOrdersDesc();

    Optional<Order> findById(Long id);

    Order saveOrder(Long id, String action, List<Long> productIds, List<Integer> quantities);

    Optional<Order> validateOrder(Long id);
}


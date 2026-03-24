package fr.amu.univ.miage.m1.glq.mrs.bbom.infrastructure.adapter.out.persistence;

import fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.out.OrderPersistencePort;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Order;
import fr.amu.univ.miage.m1.glq.mrs.bbom.infrastructure.persistence.repository.OrderRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class OrderPersistenceAdapter implements OrderPersistencePort {

    private final OrderRepository orderRepository;

    public OrderPersistenceAdapter(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public List<Order> findAllByOrderByIdDesc() {
        return orderRepository.findAllByOrderByIdDesc();
    }

    @Override
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    @Override
    public Order save(Order order) {
        return orderRepository.save(order);
    }
}



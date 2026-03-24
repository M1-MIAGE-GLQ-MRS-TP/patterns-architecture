package fr.amu.univ.miage.m1.glq.mrs.bbom.orders.application;

import fr.amu.univ.miage.m1.glq.mrs.bbom.orders.domain.Order;
import fr.amu.univ.miage.m1.glq.mrs.bbom.orders.domain.OrderStatus;
import fr.amu.univ.miage.m1.glq.mrs.bbom.orders.infrastructure.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAllByOrderByIdDesc() {
        return orderRepository.findAllByOrderByIdDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    @Override
    public Order create() {
        Order order = new Order();
        order.setStatus(OrderStatus.DRAFT);
        return order;
    }

    @Override
    public Order save(Order order) {
        if (order.getStatus() == null) {
            order.setStatus(OrderStatus.DRAFT);
        }
        return orderRepository.save(order);
    }

    @Override
    public Order validate(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Commande introuvable: #" + id));
        order.setStatus(OrderStatus.VALIDATED);
        return orderRepository.save(order);
    }
}



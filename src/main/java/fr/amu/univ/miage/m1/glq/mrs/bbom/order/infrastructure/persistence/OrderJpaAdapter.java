package fr.amu.univ.miage.m1.glq.mrs.bbom.order.infrastructure.persistence;

import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.Order;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.OrderLine;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.spi.Orders;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.infrastructure.persistence.entity.OrderEntity;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.infrastructure.persistence.entity.OrderLineEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class OrderJpaAdapter implements Orders {

    private final OrderRepository orderRepository;

    public OrderJpaAdapter(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public List<Order> findAllByOrderByIdDesc() {
        return orderRepository.findAllByOrderByIdDesc().stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Order save(Order order) {
        OrderEntity saved = orderRepository.save(toEntity(order));
        return toDomain(saved);
    }

    private Order toDomain(OrderEntity entity) {
        Order order = new Order();
        order.setId(entity.getId());
        order.setStatus(entity.getStatus());

        List<OrderLine> lines = new ArrayList<>();
        for (OrderLineEntity lineEntity : entity.getLines()) {
            OrderLine line = new OrderLine();
            line.setId(lineEntity.getId());
            line.setProductId(lineEntity.getProductId());
            line.setQuantity(lineEntity.getQuantity());
            line.setLinePrice(lineEntity.getLinePrice());
            lines.add(line);
        }
        order.setLines(lines);
        return order;
    }

    private OrderEntity toEntity(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.setId(order.getId());
        entity.setStatus(order.getStatus());

        List<OrderLineEntity> lineEntities = new ArrayList<>();
        for (OrderLine line : order.getLines()) {
            OrderLineEntity lineEntity = new OrderLineEntity();
            lineEntity.setId(line.getId());
            lineEntity.setOrder(entity);
            lineEntity.setProductId(line.getProductId());
            lineEntity.setQuantity(line.getQuantity());
            lineEntity.setLinePrice(line.getLinePrice());
            lineEntities.add(lineEntity);
        }
        entity.setLines(lineEntities);
        return entity;
    }
}


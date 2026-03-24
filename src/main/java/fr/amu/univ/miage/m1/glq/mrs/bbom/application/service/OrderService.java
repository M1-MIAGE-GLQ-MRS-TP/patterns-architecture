package fr.amu.univ.miage.m1.glq.mrs.bbom.application.service;

import fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.in.OrderUseCase;
import fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.out.OrderPersistencePort;
import fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.out.ProductPersistencePort;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Order;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderLine;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderStatus;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderService implements OrderUseCase {

    private final OrderPersistencePort orderPersistencePort;
    private final ProductPersistencePort productPersistencePort;

    public OrderService(OrderPersistencePort orderPersistencePort, ProductPersistencePort productPersistencePort) {
        this.orderPersistencePort = orderPersistencePort;
        this.productPersistencePort = productPersistencePort;
    }

    @Override
    public List<Order> listOrdersDesc() {
        return orderPersistencePort.findAllByOrderByIdDesc();
    }

    @Override
    public Optional<Order> findById(Long id) {
        return orderPersistencePort.findById(id);
    }

    @Override
    @Transactional
    public Order saveOrder(Long id, String action, List<Long> productIds, List<Integer> quantities) {
        Order order = (id == null)
                ? new Order()
                : orderPersistencePort.findById(id).orElseGet(Order::new);

        if (order.getStatus() == null) {
            order.setStatus(OrderStatus.DRAFT);
        }

        order.getLines().clear();

        List<Long> safeProductIds = productIds == null ? List.of() : productIds;
        List<Integer> safeQuantities = quantities == null ? List.of() : quantities;
        List<Product> foundProducts = productPersistencePort.findAllById(safeProductIds);
        Map<Long, Product> productsById = new HashMap<>();
        for (Product product : foundProducts) {
            productsById.put(product.getId(), product);
        }

        for (int i = 0; i < Math.min(safeProductIds.size(), safeQuantities.size()); i++) {
            Long productId = safeProductIds.get(i);
            Integer quantity = safeQuantities.get(i);
            if (quantity == null || quantity <= 0) {
                continue;
            }

            Product product = productsById.get(productId);
            if (product == null) {
                continue;
            }

            OrderLine line = new OrderLine();
            line.setOrder(order);
            line.setProduct(product);
            line.setQuantity(quantity);
            line.setLinePrice(normalizePrice(product.getPrice().multiply(BigDecimal.valueOf(quantity))));
            order.getLines().add(line);
        }

        if ("validate".equalsIgnoreCase(action)) {
            order.setStatus(OrderStatus.VALIDATED);
        } else if (order.getStatus() == null) {
            order.setStatus(OrderStatus.DRAFT);
        }

        return orderPersistencePort.save(order);
    }

    @Override
    @Transactional
    public Optional<Order> validateOrder(Long id) {
        Optional<Order> order = orderPersistencePort.findById(id);
        if (order.isEmpty()) {
            return Optional.empty();
        }
        order.get().setStatus(OrderStatus.VALIDATED);
        return Optional.of(orderPersistencePort.save(order.get()));
    }

    private BigDecimal normalizePrice(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}


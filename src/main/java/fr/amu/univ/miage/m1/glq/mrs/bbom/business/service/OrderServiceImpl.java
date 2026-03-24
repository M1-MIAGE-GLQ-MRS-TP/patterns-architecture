package fr.amu.univ.miage.m1.glq.mrs.bbom.business.service;

import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.Order;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.OrderLine;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.OrderStatus;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.Product;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.repository.OrderRepository;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/**
 * Service implementation for Order business logic.
 */
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderServiceImpl(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    /**
     * Finds all orders in descending ID order.
     */
    @Override
    public List<Order> findAll() {
        return orderRepository.findAllByOrderByIdDesc();
    }

    /**
     * Finds an order by ID.
     */
    @Override
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    /**
     * Creates a new draft order.
     */
    @Override
    public Order createDraft() {
        Order order = new Order();
        order.setStatus(OrderStatus.DRAFT);
        return orderRepository.save(order);
    }

    /**
     * Saves or updates order with lines.
     * Clears existing lines and adds new ones.
     */
    @Override
    @Transactional
    public Order saveOrder(Long orderId, List<Long> productIds, List<Integer> quantities) {
        Order order;
        if (orderId == null) {
            order = new Order();
            order.setStatus(OrderStatus.DRAFT);
        } else {
            order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        }

        order.getLines().clear();
        List<Product> foundProducts = productRepository.findAllById(productIds == null ? List.of() : productIds);

        if (productIds != null && quantities != null) {
            for (int i = 0; i < Math.min(productIds.size(), quantities.size()); i++) {
                Long productId = productIds.get(i);
                Integer quantity = quantities.get(i);

                if (quantity == null || quantity <= 0) {
                    continue;
                }

                Product product = foundProducts.stream()
                        .filter(p -> p.getId().equals(productId))
                        .findFirst()
                        .orElse(null);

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
        }

        return orderRepository.save(order);
    }

    /**
     * Validates an order (changes status from DRAFT to VALIDATED).
     */
    @Override
    @Transactional
    public Order validateOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        order.setStatus(OrderStatus.VALIDATED);
        return orderRepository.save(order);
    }

    /**
     * Saves order and immediately validates it.
     */
    @Override
    @Transactional
    public Order saveAndValidateOrder(Long orderId, List<Long> productIds, List<Integer> quantities) {
        Order order = saveOrder(orderId, productIds, quantities);
        order.setStatus(OrderStatus.VALIDATED);
        return orderRepository.save(order);
    }

    /**
     * Normalizes price to 2 decimal places (HALF_UP rounding).
     */
    private BigDecimal normalizePrice(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}


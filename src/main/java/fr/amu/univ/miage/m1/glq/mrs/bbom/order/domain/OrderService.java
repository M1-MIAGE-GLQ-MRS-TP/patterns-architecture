package fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain;

import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.FindOrder;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.ListOrders;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.SaveOrder;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.ValidateOrder;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.spi.Orders;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.spi.ProductCatalog;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class OrderService implements FindOrder, ListOrders, SaveOrder, ValidateOrder {

    private final Orders orders;
    private final ProductCatalog productCatalog;

    public OrderService(Orders orders, ProductCatalog productCatalog) {
        this.orders = orders;
        this.productCatalog = productCatalog;
    }

    @Override
    public List<Order> listDesc() {
        return orders.findAllByOrderByIdDesc();
    }

    @Override
    public Optional<Order> findById(Long id) {
        return orders.findById(id);
    }

    @Override
    public Order save(Long id, String action, List<Long> productIds, List<Integer> quantities) {
        Order order = (id == null) ? new Order() : orders.findById(id).orElseGet(Order::new);

        if (order.getStatus() == null) {
            order.setStatus(OrderStatus.DRAFT);
        }

        order.getLines().clear();

        List<Long> safeProductIds = productIds == null ? List.of() : productIds;
        List<Integer> safeQuantities = quantities == null ? List.of() : quantities;
        List<ProductSnapshot> foundProducts = productCatalog.findByIds(safeProductIds);
        Map<Long, ProductSnapshot> productsById = new HashMap<>();
        for (ProductSnapshot product : foundProducts) {
            productsById.put(product.id(), product);
        }

        for (int i = 0; i < Math.min(safeProductIds.size(), safeQuantities.size()); i++) {
            OrderLine line = createOrderLine(safeProductIds.get(i), safeQuantities.get(i), productsById);
            if (line != null) {
                order.getLines().add(line);
            }
        }

        if ("validate".equalsIgnoreCase(action)) {
            order.setStatus(OrderStatus.VALIDATED);
        }

        return orders.save(order);
    }

    private OrderLine createOrderLine(Long productId, Integer quantity, Map<Long, ProductSnapshot> productsById) {
        if (quantity == null || quantity <= 0) {
            return null;
        }

        ProductSnapshot product = productsById.get(productId);
        if (product == null || product.price() == null) {
            return null;
        }

        OrderLine line = new OrderLine();
        line.setProductId(product.id());
        line.setQuantity(quantity);
        line.setLinePrice(normalizePrice(product.price().multiply(BigDecimal.valueOf(quantity))));
        return line;
    }

    @Override
    public Optional<Order> validate(Long id) {
        Optional<Order> order = orders.findById(id);
        if (order.isEmpty()) {
            return Optional.empty();
        }
        order.get().setStatus(OrderStatus.VALIDATED);
        return Optional.of(orders.save(order.get()));
    }

    private BigDecimal normalizePrice(BigDecimal value) {
        return Objects.requireNonNullElse(value, BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }
}


package fr.amu.univ.miage.m1.glq.mrs.bbom;

import fr.amu.univ.miage.m1.glq.mrs.bbom.business.service.OrderService;
import fr.amu.univ.miage.m1.glq.mrs.bbom.business.service.ProductService;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.Order;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.OrderLine;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.OrderStatus;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.Product;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.repository.OrderRepository;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Characterization tests for the refactored n-tier architecture.
 */
@SpringBootTest
@Transactional
class BbomCharacterizationTests {

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void seedShouldGenerateTenCoherentProducts() {
        List<Product> products = productService.findAll();

        assertEquals(10, products.size());
        for (Product product : products) {
            assertNotNull(product.getId());
            assertNotNull(product.getName());
            assertFalse(product.getName().isBlank());
            assertNotNull(product.getPrice());
            assertTrue(product.getPrice().compareTo(BigDecimal.ONE) >= 0);
            assertTrue(product.getPrice().compareTo(new BigDecimal("18.00")) <= 0);
        }
    }

    @Test
    void createProductValidPersistsNameTrimAndPriceScale() {
        long beforeCount = productService.findAll().size();

        var product = productService.create("  Product test  ", new BigDecimal("3.456"));

        assertEquals(beforeCount + 1, productService.findAll().size());
        assertEquals("Product test", product.getName());
        assertEquals(new BigDecimal("3.46"), product.getPrice());
    }

    @Test
    void createProductInvalidThrowsException() {
        try {
            productService.create("   ", new BigDecimal("2.00"));
            assertTrue(false, "Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("name cannot be blank"));
        }
    }

    @Test
    void deleteProductRemovesWhenUnused() {
        Product product = createProduct("Disposable", "4.20");
        long productId = product.getId();

        productService.delete(productId);

        assertFalse(productRepository.existsById(productId));
    }

    @Test
    void saveOrderCreatesDraftAndCalculatesTotal() {
        Product p1 = createProduct("Notebook test", "5.50");
        Product p2 = createProduct("Pen test", "1.25");

        Order savedOrder = orderService.saveOrder(null, List.of(p1.getId(), p2.getId()), List.of(2, 4));

        assertEquals(OrderStatus.DRAFT, savedOrder.getStatus());
        assertEquals(2, savedOrder.getLines().size());

        BigDecimal expected = new BigDecimal("16.00");
        assertEquals(expected, savedOrder.getTotalPrice());
    }

    @Test
    void saveAndValidateOrderChangesStatusToValidated() {
        Product p1 = createProduct("Planner test", "9.00");

        Order savedOrder = orderService.saveAndValidateOrder(null, List.of(p1.getId()), List.of(1));

        assertEquals(OrderStatus.VALIDATED, savedOrder.getStatus());
    }

    @Test
    void saveOrderIgnoresInvalidLinesAndUnknownProducts() {
        Product p1 = createProduct("Binder test", "6.00");

        Order savedOrder = orderService.saveOrder(null, List.of(p1.getId(), 999999L), List.of(0, 3));

        assertEquals(0, savedOrder.getLines().size());
        assertEquals(new BigDecimal("0.00"), savedOrder.getTotalPrice());
    }

    @Test
    void findOrderById() {
        Product product = createProduct("Product for order", "8.50");
        Order order = createDraftOrderWithLine(product, 1);

        var foundOrder = orderService.findById(order.getId());

        assertTrue(foundOrder.isPresent());
        assertEquals(order.getId(), foundOrder.get().getId());
    }

    @Test
    void validateOrderExistingChangesStatusToValidated() {
        Product product = createProduct("Product validate", "2.20");
        Order order = createDraftOrderWithLine(product, 3);

        Order validatedOrder = orderService.validateOrder(order.getId());

        assertEquals(OrderStatus.VALIDATED, validatedOrder.getStatus());
    }

    @Test
    void totalPriceIgnoresLinesWithoutPrice() {
        Order order = new Order();

        OrderLine l1 = new OrderLine();
        l1.setLinePrice(new BigDecimal("12.30"));
        l1.setOrder(order);

        OrderLine l2 = new OrderLine();
        l2.setLinePrice(null);
        l2.setOrder(order);

        order.getLines().add(l1);
        order.getLines().add(l2);

        assertEquals(new BigDecimal("12.30"), order.getTotalPrice());
    }

    @Test
    void listAllOrders() {
        Product product = createProduct("Product list", "5.00");
        Order order = createDraftOrderWithLine(product, 2);

        List<Order> orders = orderService.findAll();

        assertTrue(orders.stream().anyMatch(o -> o.getId().equals(order.getId())));
    }

    @Test
    void createProductWithNegativePriceThrowsException() {
        try {
            productService.create("Invalid", new BigDecimal("-5.00"));
            assertTrue(false, "Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("positive"));
        }
    }

    @Test
    void createProductWithNullPriceThrowsException() {
        try {
            productService.create("Invalid", null);
            assertTrue(false, "Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("positive"));
        }
    }

    @Test
    void validateNonExistentOrderThrowsException() {
        try {
            orderService.validateOrder(999999L);
            assertTrue(false, "Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not found"));
        }
    }

    private Product createProduct(String name, String price) {
        return productService.create(name, new BigDecimal(price));
    }

    private Order createDraftOrderWithLine(Product product, int quantity) {
        Order order = orderService.saveOrder(null, List.of(product.getId()), List.of(quantity));
        assertEquals(OrderStatus.DRAFT, order.getStatus());
        return order;
    }
}


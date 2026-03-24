package fr.amu.univ.miage.m1.glq.mrs.bbom;

import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Order;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderLine;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.OrderStatus;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Product;
import fr.amu.univ.miage.m1.glq.mrs.bbom.infrastructure.persistence.repository.OrderRepository;
import fr.amu.univ.miage.m1.glq.mrs.bbom.infrastructure.persistence.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BbomCharacterizationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void seedShouldGenerateTenCoherentProducts() {
        List<Product> products = productRepository.findAll();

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
    void homeRedirigeVersOrders() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));
    }

    @Test
    void listOrdersDesactiveNouvelleCommandeQuandAucunProduit() throws Exception {
        productRepository.deleteAll();

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("orders"))
                .andExpect(model().attribute("newOrderEnabled", false));
    }

    @Test
    void newOrderRedirectsWithErrorWhenNoProducts() throws Exception {
        productRepository.deleteAll();

        mockMvc.perform(get("/orders/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void newOrderDisplaysFormWhenProductsAvailable() throws Exception {
        mockMvc.perform(get("/orders/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("order-form"))
                .andExpect(model().attributeExists("order"))
                .andExpect(model().attributeExists("products"));
    }

    @Test
    void createProductValidPersistsNameTrimAndPriceScale() throws Exception {
        long beforeCount = productRepository.count();

        mockMvc.perform(post("/products")
                        .param("name", "  Product test  ")
                        .param("price", "3.456")
                        .param("redirectPath", "/orders"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("success"));

        List<Product> products = productRepository.findAll();
        assertEquals(beforeCount + 1, products.size());

        Product created = products.stream()
                .filter(p -> "Product test".equals(p.getName()))
                .findFirst()
                .orElseThrow();
        assertEquals(new BigDecimal("3.46"), created.getPrice());
    }

    @Test
    void createProductInvalidDoesNotPersist() throws Exception {
        long beforeCount = productRepository.count();

        mockMvc.perform(post("/products")
                        .param("name", "   ")
                        .param("price", "2.00")
                        .param("redirectPath", "/orders"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("error"));

        assertEquals(beforeCount, productRepository.count());
    }

    @Test
    void deleteProductRemovesWhenUnused() throws Exception {
        Product product = createProduct("Disposable", "4.20");

        mockMvc.perform(post("/products/{id}/delete", product.getId())
                        .param("redirectPath", "/orders"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("success"));

        assertFalse(productRepository.existsById(product.getId()));
    }

    @Test
    void deleteProductUsedInOrderShowsBehavior() throws Exception {
        Product product = createProduct("Locked product", "7.00");
        createDraftOrderWithLine(product, 2);

        mockMvc.perform(post("/products/{id}/delete", product.getId())
                        .param("redirectPath", "/orders"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("success"));
    }

    @Test
    void saveOrderCreatesDraftAndCalculatesTotal() throws Exception {
        Product p1 = createProduct("Notebook test", "5.50");
        Product p2 = createProduct("Pen test", "1.25");

        mockMvc.perform(post("/orders/save")
                        .param("action", "save")
                        .param("productIds", p1.getId().toString(), p2.getId().toString())
                        .param("quantities", "2", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("success"));

        Order saved = orderRepository.findAllByOrderByIdDesc().getFirst();
        assertEquals(OrderStatus.DRAFT, saved.getStatus());
        assertEquals(2, saved.getLines().size());

        BigDecimal expected = new BigDecimal("16.00").setScale(2, RoundingMode.HALF_UP);
        assertEquals(expected, saved.getTotalPrice());
    }

    @Test
    void saveOrderValidateChangesStatusToValidated() throws Exception {
        Product p1 = createProduct("Planner test", "9.00");

        mockMvc.perform(post("/orders/save")
                        .param("action", "validate")
                        .param("productIds", p1.getId().toString())
                        .param("quantities", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        Order saved = orderRepository.findAllByOrderByIdDesc().getFirst();
        assertEquals(OrderStatus.VALIDATED, saved.getStatus());
    }

    @Test
    void saveOrderIgnoresInvalidLinesAndUnknownProducts() throws Exception {
        Product p1 = createProduct("Binder test", "6.00");

        mockMvc.perform(post("/orders/save")
                        .param("action", "save")
                        .param("productIds", p1.getId().toString(), "999999")
                        .param("quantities", "0", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"));

        Order saved = orderRepository.findAllByOrderByIdDesc().getFirst();
        assertEquals(0, saved.getLines().size());
        assertEquals(new BigDecimal("0.00"), saved.getTotalPrice());
    }

    @Test
    void editOrderNotFoundRedirectsWithError() throws Exception {
        mockMvc.perform(get("/orders/{id}/edit", 999999L))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void editOrderExistingDisplaysForm() throws Exception {
        Product product = createProduct("Product edit", "8.50");
        Order order = createDraftOrderWithLine(product, 1);

        mockMvc.perform(get("/orders/{id}/edit", order.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("order-form"))
                .andExpect(model().attributeExists("order"))
                .andExpect(model().attributeExists("products"));
    }

    @Test
    void validateOrderNotFoundRedirectsWithError() throws Exception {
        mockMvc.perform(post("/orders/{id}/validate", 999999L))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    void validateOrderExistingChangesStatusToValidated() throws Exception {
        Product product = createProduct("Product validate", "2.20");
        Order order = createDraftOrderWithLine(product, 3);

        mockMvc.perform(post("/orders/{id}/validate", order.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/orders"))
                .andExpect(flash().attributeExists("success"));

        Order updated = orderRepository.findById(order.getId()).orElseThrow();
        assertEquals(OrderStatus.VALIDATED, updated.getStatus());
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

    private Product createProduct(String name, String price) {
        Product p = new Product();
        p.setName(name);
        p.setPrice(new BigDecimal(price).setScale(2, RoundingMode.HALF_UP));
        return productRepository.save(p);
    }

    private Order createDraftOrderWithLine(Product product, int quantity) {
        Order order = new Order();
        order.setStatus(OrderStatus.DRAFT);

        OrderLine line = new OrderLine();
        line.setOrder(order);
        line.setProduct(product);
        line.setQuantity(quantity);
        line.setLinePrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP));

        order.getLines().add(line);
        return orderRepository.save(order);
    }
}


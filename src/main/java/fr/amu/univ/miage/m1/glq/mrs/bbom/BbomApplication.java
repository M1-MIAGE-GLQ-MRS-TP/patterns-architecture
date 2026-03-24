package fr.amu.univ.miage.m1.glq.mrs.bbom;

import fr.amu.univ.miage.m1.glq.mrs.bbom.model.Order;
import fr.amu.univ.miage.m1.glq.mrs.bbom.model.OrderLine;
import fr.amu.univ.miage.m1.glq.mrs.bbom.model.OrderStatus;
import fr.amu.univ.miage.m1.glq.mrs.bbom.model.Product;
import fr.amu.univ.miage.m1.glq.mrs.bbom.repository.OrderRepository;
import fr.amu.univ.miage.m1.glq.mrs.bbom.repository.ProductRepository;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Big Ball of Mud
 */
@SpringBootApplication
public class BbomApplication {

    public static void main(String[] args) {
        SpringApplication.run(BbomApplication.class, args);
    }

    /**
     * Seeds database with 10 dummy products on startup if empty.
     */
    @Bean
    CommandLineRunner seedProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() > 0) {
                return;
            }

            Faker faker = new Faker(new Locale("fr"));
            for (int i = 0; i < 10; i++) {
                String productType = faker.options().option(
                        "Cahier",
                        "Stylo",
                        "Classeur",
                        "Agenda",
                        "Surligneur",
                        "Ramette papier"
                );
                String tier = faker.options().option("Eco", "Standard", "Pro", "Premium");
                String productName = productType + " " + tier + " " + faker.bothify("##");

                int minimumPrice;
                int maximumPrice;
                switch (productType) {
                    case "Stylo", "Surligneur" -> {
                        minimumPrice = 1;
                        maximumPrice = 6;
                    }
                    case "Cahier", "Agenda" -> {
                        minimumPrice = 3;
                        maximumPrice = 15;
                    }
                    case "Classeur" -> {
                        minimumPrice = 5;
                        maximumPrice = 18;
                    }
                    default -> {
                        minimumPrice = 4;
                        maximumPrice = 12;
                    }
                }

                BigDecimal productPrice = BigDecimal.valueOf(faker.number().randomDouble(2, minimumPrice, maximumPrice))
                        .setScale(2, RoundingMode.HALF_UP);

                Product product = new Product();
                product.setName(productName);
                product.setPrice(productPrice);
                productRepository.save(product);
            }
        };
    }

    /**
     * Mud Controller: All business logic mixed with HTTP handling.
     */
    @Controller
    public static class MudController {

        private final ProductRepository productRepository;
        private final OrderRepository orderRepository;

        public MudController(ProductRepository productRepository, OrderRepository orderRepository) {
            this.productRepository = productRepository;
            this.orderRepository = orderRepository;
        }

        /**
         * Home page redirects to orders list.
         */
        @GetMapping("/")
        public String home() {
            return "redirect:/orders";
        }

        /**
         * Lists all orders in descending ID order.
         */
        @GetMapping("/orders")
        public String listOrders(Model model) {
            model.addAttribute("orders", orderRepository.findAllByOrderByIdDesc());
            model.addAttribute("newOrderEnabled", !productRepository.findAll().isEmpty());
            return "orders";
        }

        /**
         * Displays form to create new order.
         * Redirects with error if no products exist.
         */
        @GetMapping("/orders/new")
        public String newOrder(Model model, RedirectAttributes redirectAttributes) {
            List<Product> products = productRepository.findAll();
            if (products.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Créez au moins un produit avant de créer une commande.");
                return "redirect:/orders";
            }
            model.addAttribute("order", new Order());
            model.addAttribute("products", products);
            return "order-form";
        }

        /**
         * Displays form to edit existing order.
         * Redirects with error if order not found.
         */
        @GetMapping("/orders/{id}/edit")
        public String editOrder(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
            Optional<Order> order = orderRepository.findById(id);
            if (order.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Commande introuvable: #" + id);
                return "redirect:/orders";
            }
            model.addAttribute("order", order.get());
            model.addAttribute("products", productRepository.findAll());
            return "order-form";
        }

        /**
         * Creates a new product or updates existing one.
         */
        @PostMapping("/products")
        public String createProduct(
                @RequestParam String name,
                @RequestParam BigDecimal price,
                @RequestParam(defaultValue = "/orders") String redirectPath,
                RedirectAttributes redirectAttributes
        ) {
            Product product = new Product();
            product.setName(name == null ? "" : name.trim());
            product.setPrice(normalizePrice(price));
            if (product.getName().isBlank() || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                redirectAttributes.addFlashAttribute("error", "Produit invalide (nom/prix).");
                return "redirect:" + redirectPath;
            }
            productRepository.save(product);
            redirectAttributes.addFlashAttribute("success", "Produit créé: " + product.getName());
            return "redirect:" + redirectPath;
        }

        /**
         * Deletes a product by ID.
         */
        @PostMapping("/products/{id}/delete")
        public String deleteProduct(
                @PathVariable Long id,
                @RequestParam(defaultValue = "/orders") String redirectPath,
                RedirectAttributes redirectAttributes
        ) {
            try {
                productRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("success", "Produit supprimé (#" + id + ").");
            } catch (DataIntegrityViolationException exception) {
                redirectAttributes.addFlashAttribute("error", "Produit utilisé dans des commandes, suppression refusée.");
            }
            return "redirect:" + redirectPath;
        }

        /**
         * Saves or validates order.
         * Action parameter controls whether to save as draft or immediately validate.
         */
        @PostMapping("/orders/save")
        @Transactional
        public String saveOrder(
                @RequestParam(required = false) Long id,
                @RequestParam(defaultValue = "save") String action,
                @RequestParam(required = false, name = "productIds") List<Long> productIds,
                @RequestParam(required = false, name = "quantities") List<Integer> quantities,
                RedirectAttributes redirectAttributes
        ) {
            Order order = (id == null)
                    ? new Order()
                    : orderRepository.findById(id).orElseGet(Order::new);

            if (order.getStatus() == null) {
                order.setStatus(OrderStatus.DRAFT);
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

                    Product foundProduct = null;
                    for (Product p : foundProducts) {
                        if (p.getId().equals(productId)) {
                            foundProduct = p;
                            break;
                        }
                    }
                    if (foundProduct == null) {
                        continue;
                    }

                    OrderLine line = new OrderLine();
                    line.setOrder(order);
                    line.setProduct(foundProduct);
                    line.setQuantity(quantity);
                    line.setLinePrice(normalizePrice(foundProduct.getPrice().multiply(BigDecimal.valueOf(quantity))));
                    order.getLines().add(line);
                }
            }

            if ("validate".equalsIgnoreCase(action)) {
                order.setStatus(OrderStatus.VALIDATED);
            } else if (order.getStatus() == null) {
                order.setStatus(OrderStatus.DRAFT);
            }

            Order savedOrder = orderRepository.save(order);
            redirectAttributes.addFlashAttribute("success", "Commande #" + savedOrder.getId() + " sauvegardée.");
            return "redirect:/orders";
        }

        /**
         * Validates an existing order (changes status from DRAFT to VALIDATED).
         */
        @PostMapping("/orders/{id}/validate")
        public String validateOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
            Optional<Order> order = orderRepository.findById(id);
            if (order.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Commande introuvable: #" + id);
                return "redirect:/orders";
            }
            order.get().setStatus(OrderStatus.VALIDATED);
            orderRepository.save(order.get());
            redirectAttributes.addFlashAttribute("success", "Commande #" + id + " validée.");
            return "redirect:/orders";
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

}


package fr.amu.univ.miage.m1.glq.mrs.bbom.controller;

import fr.amu.univ.miage.m1.glq.mrs.bbom.model.Order;
import fr.amu.univ.miage.m1.glq.mrs.bbom.model.OrderLine;
import fr.amu.univ.miage.m1.glq.mrs.bbom.model.OrderStatus;
import fr.amu.univ.miage.m1.glq.mrs.bbom.model.Product;
import fr.amu.univ.miage.m1.glq.mrs.bbom.service.OrderService;
import fr.amu.univ.miage.m1.glq.mrs.bbom.service.ProductService;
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
import java.util.Optional;

@Controller
public class OrderController {

    private final ProductService productService;
    private final OrderService orderService;

    public OrderController(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    public String listOrders(Model model) {
        model.addAttribute("orders", orderService.findAllByOrderByIdDesc());
        model.addAttribute("newOrderEnabled", productService.count() > 0);
        return "orders";
    }

    @GetMapping("/orders/new")
    public String newOrder(Model model, RedirectAttributes redirectAttributes) {
        List<Product> products = productService.findAll();
        if (products.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Créez au moins un produit avant de créer une commande.");
            return "redirect:/orders";
        }
        model.addAttribute("order", new Order());
        model.addAttribute("products", products);
        return "order-form";
    }

    @GetMapping("/orders/{id}/edit")
    public String editOrder(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Order> order = orderService.findById(id);
        if (order.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Commande introuvable: #" + id);
            return "redirect:/orders";
        }
        model.addAttribute("order", order.get());
        model.addAttribute("products", productService.findAll());
        return "order-form";
    }

    @PostMapping("/products")
    public String createProduct(
            @RequestParam String name,
            @RequestParam BigDecimal price,
            @RequestParam(defaultValue = "/orders") String redirectPath,
            RedirectAttributes redirectAttributes
    ) {
        try {
            if ((name == null || name.trim().isBlank()) || (price != null && price.compareTo(BigDecimal.ZERO) < 0)) {
                redirectAttributes.addFlashAttribute("error", "Produit invalide (nom/prix).");
                return "redirect:" + redirectPath;
            }
            Product product = productService.create(name, price);
            redirectAttributes.addFlashAttribute("success", "Produit créé: " + product.getName());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la création du produit.");
        }
        return "redirect:" + redirectPath;
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(
            @PathVariable Long id,
            @RequestParam(defaultValue = "/orders") String redirectPath,
            RedirectAttributes redirectAttributes
    ) {
        try {
            productService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Produit supprimé (#" + id + ").");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("error", "Produit utilisé dans des commandes, suppression refusée.");
        }
        return "redirect:" + redirectPath;
    }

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
                ? orderService.create()
                : orderService.findById(id).orElseGet(() -> orderService.create());

        if (order.getStatus() == null) {
            order.setStatus(OrderStatus.DRAFT);
        }

        order.getLines().clear();
        List<Product> foundProducts = (productIds == null || productIds.isEmpty()) 
                ? List.of() 
                : productIds.stream()
                    .map(productService::findById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();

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

        Order savedOrder = orderService.save(order);
        redirectAttributes.addFlashAttribute("success", "Commande #" + savedOrder.getId() + " sauvegardée.");
        return "redirect:/orders";
    }

    @PostMapping("/orders/{id}/validate")
    public String validateOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.validate(id);
            redirectAttributes.addFlashAttribute("success", "Commande #" + id + " validée.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders";
    }

    private BigDecimal normalizePrice(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}


package fr.amu.univ.miage.m1.glq.mrs.bbom.presentation.controller;

import fr.amu.univ.miage.m1.glq.mrs.bbom.business.service.OrderService;
import fr.amu.univ.miage.m1.glq.mrs.bbom.business.service.ProductService;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Controller for order management.
 */
@Controller
public class OrderController {

    private final OrderService orderService;
    private final ProductService productService;

    public OrderController(OrderService orderService, ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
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
        model.addAttribute("orders", orderService.findAll());
        model.addAttribute("newOrderEnabled", !productService.findAll().isEmpty());
        return "orders";
    }

    /**
     * Displays form to create new order.
     * Redirects with error if no products exist.
     */
    @GetMapping("/orders/new")
    public String newOrder(Model model, RedirectAttributes redirectAttributes) {
        List<?> products = productService.findAll();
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
        Optional<Order> order = orderService.findById(id);
        if (order.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Commande introuvable: #" + id);
            return "redirect:/orders";
        }
        model.addAttribute("order", order.get());
        model.addAttribute("products", productService.findAll());
        return "order-form";
    }

    /**
     * Saves or validates order.
     * Action parameter controls whether to save as draft or immediately validate.
     */
    @PostMapping("/orders/save")
    public String saveOrder(
            @RequestParam(required = false) Long id,
            @RequestParam(defaultValue = "save") String action,
            @RequestParam(required = false, name = "productIds") List<Long> productIds,
            @RequestParam(required = false, name = "quantities") List<Integer> quantities,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Order savedOrder;
            if ("validate".equalsIgnoreCase(action)) {
                savedOrder = orderService.saveAndValidateOrder(id, productIds, quantities);
            } else {
                savedOrder = orderService.saveOrder(id, productIds, quantities);
            }

            redirectAttributes.addFlashAttribute("success", "Commande #" + savedOrder.getId() + " sauvegardée.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la sauvegarde: " + e.getMessage());
        }
        return "redirect:/orders";
    }

    /**
     * Validates an existing order (changes status from DRAFT to VALIDATED).
     */
    @PostMapping("/orders/{id}/validate")
    public String validateOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.validateOrder(id);
            redirectAttributes.addFlashAttribute("success", "Commande #" + id + " validée.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Commande introuvable: #" + id);
        }
        return "redirect:/orders";
    }
}


package fr.amu.univ.miage.m1.glq.mrs.bbom.infrastructure.adapter.in.web;

import fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.in.OrderUseCase;
import fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.in.ProductUseCase;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Order;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Product;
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

@Controller
public class OrderController {

    private final ProductUseCase productUseCase;
    private final OrderUseCase orderUseCase;

    public OrderController(ProductUseCase productUseCase, OrderUseCase orderUseCase) {
        this.productUseCase = productUseCase;
        this.orderUseCase = orderUseCase;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    public String listOrders(Model model) {
        model.addAttribute("orders", orderUseCase.listOrdersDesc());
        model.addAttribute("newOrderEnabled", productUseCase.hasProducts());
        return "orders";
    }

    @GetMapping("/orders/new")
    public String newOrder(Model model, RedirectAttributes redirectAttributes) {
        List<Product> products = productUseCase.listProducts();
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
        Optional<Order> order = orderUseCase.findById(id);
        if (order.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Commande introuvable: #" + id);
            return "redirect:/orders";
        }
        model.addAttribute("order", order.get());
        model.addAttribute("products", productUseCase.listProducts());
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
            Product created = productUseCase.createProduct(name, price);
            redirectAttributes.addFlashAttribute("success", "Produit créé: " + created.getName());
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", "Produit invalide (nom/prix).");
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
            productUseCase.deleteProduct(id);
            redirectAttributes.addFlashAttribute("success", "Produit supprimé (#" + id + ").");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("error", "Produit utilisé dans des commandes, suppression refusée.");
        }
        return "redirect:" + redirectPath;
    }

    @PostMapping("/orders/save")
    public String saveOrder(
            @RequestParam(required = false) Long id,
            @RequestParam(defaultValue = "save") String action,
            @RequestParam(required = false, name = "productIds") List<Long> productIds,
            @RequestParam(required = false, name = "quantities") List<Integer> quantities,
            RedirectAttributes redirectAttributes
    ) {
        Order savedOrder = orderUseCase.saveOrder(id, action, productIds, quantities);
        redirectAttributes.addFlashAttribute("success", "Commande #" + savedOrder.getId() + " sauvegardée.");
        return "redirect:/orders";
    }

    @PostMapping("/orders/{id}/validate")
    public String validateOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Order> order = orderUseCase.validateOrder(id);
        if (order.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Commande introuvable: #" + id);
            return "redirect:/orders";
        }
        redirectAttributes.addFlashAttribute("success", "Commande #" + id + " validée.");
        return "redirect:/orders";
    }
}



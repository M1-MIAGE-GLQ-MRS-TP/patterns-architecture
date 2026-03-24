package fr.amu.univ.miage.m1.glq.mrs.bbom.order.infrastructure.web;

import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.FindOrder;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.ListOrders;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.SaveOrder;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.ValidateOrder;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.Order;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.HasProducts;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.ListProducts;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.Product;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class OrderController {

    private final ListProducts listProducts;
    private final HasProducts hasProducts;
    private final ListOrders listOrders;
    private final FindOrder findOrder;
    private final SaveOrder saveOrder;
    private final ValidateOrder validateOrder;

    public OrderController(
            ListProducts listProducts,
            HasProducts hasProducts,
            ListOrders listOrders,
            FindOrder findOrder,
            SaveOrder saveOrder,
            ValidateOrder validateOrder
    ) {
        this.listProducts = listProducts;
        this.hasProducts = hasProducts;
        this.listOrders = listOrders;
        this.findOrder = findOrder;
        this.saveOrder = saveOrder;
        this.validateOrder = validateOrder;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    public String listOrders(Model model) {
        model.addAttribute("orders", listOrders.listDesc());
        model.addAttribute("newOrderEnabled", hasProducts.hasProducts());
        return "orders";
    }

    @GetMapping("/orders/new")
    public String newOrder(Model model, RedirectAttributes redirectAttributes) {
        List<Product> products = listProducts.list();
        if (products.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Creez au moins un produit avant de creer une commande.");
            return "redirect:/orders";
        }
        model.addAttribute("order", new Order());
        model.addAttribute("products", products);
        return "order-form";
    }

    @GetMapping("/orders/{id}/edit")
    public String editOrder(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Order> order = findOrder.findById(id);
        if (order.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Commande introuvable: #" + id);
            return "redirect:/orders";
        }
        model.addAttribute("order", order.get());
        model.addAttribute("products", listProducts.list());
        return "order-form";
    }

    @PostMapping("/orders/save")
    public String saveOrder(
            @RequestParam(required = false) Long id,
            @RequestParam(defaultValue = "save") String action,
            @RequestParam(required = false, name = "productIds") List<Long> productIds,
            @RequestParam(required = false, name = "quantities") List<Integer> quantities,
            RedirectAttributes redirectAttributes
    ) {
        Order savedOrder = saveOrder.save(id, action, productIds, quantities);
        redirectAttributes.addFlashAttribute("success", "Commande #" + savedOrder.getId() + " sauvegardee.");
        return "redirect:/orders";
    }

    @PostMapping("/orders/{id}/validate")
    public String validateOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Order> order = validateOrder.validate(id);
        if (order.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Commande introuvable: #" + id);
            return "redirect:/orders";
        }
        redirectAttributes.addFlashAttribute("success", "Commande #" + id + " validee.");
        return "redirect:/orders";
    }
}


package fr.amu.univ.miage.m1.glq.mrs.bbom.presentation.controller;

import fr.amu.univ.miage.m1.glq.mrs.bbom.business.service.ProductService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

/**
 * Controller for product management.
 */
@Controller
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Creates a new product with validation.
     */
    @PostMapping("/products")
    public String createProduct(
            @RequestParam String name,
            @RequestParam BigDecimal price,
            @RequestParam(defaultValue = "/orders") String redirectPath,
            RedirectAttributes redirectAttributes
    ) {
        try {
            var product = productService.create(name, price);
            redirectAttributes.addFlashAttribute("success", "Produit créé: " + product.getName());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Produit invalide (nom/prix).");
        }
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
            productService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Produit supprimé (#" + id + ").");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("error", "Produit utilisé dans des commandes, suppression refusée.");
        }
        return "redirect:" + redirectPath;
    }
}


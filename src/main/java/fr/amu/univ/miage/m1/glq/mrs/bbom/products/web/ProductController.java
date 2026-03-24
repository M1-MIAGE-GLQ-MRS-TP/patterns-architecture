package fr.amu.univ.miage.m1.glq.mrs.bbom.products.web;

import fr.amu.univ.miage.m1.glq.mrs.bbom.products.application.ProductService;
import fr.amu.univ.miage.m1.glq.mrs.bbom.products.domain.Product;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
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
}


package fr.amu.univ.miage.m1.glq.mrs.bbom.product.infrastructure.web;

import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.CreateProduct;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.DeleteProduct;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.Product;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
public class ProductController {

    private final CreateProduct createProduct;
    private final DeleteProduct deleteProduct;

    public ProductController(CreateProduct createProduct, DeleteProduct deleteProduct) {
        this.createProduct = createProduct;
        this.deleteProduct = deleteProduct;
    }

    @PostMapping("/products")
    public String createProduct(
            @RequestParam String name,
            @RequestParam BigDecimal price,
            @RequestParam(defaultValue = "/orders") String redirectPath,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Product created = createProduct.create(name, price);
            redirectAttributes.addFlashAttribute("success", "Produit cree: " + created.getName());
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
            deleteProduct.delete(id);
            redirectAttributes.addFlashAttribute("success", "Produit supprime (#" + id + ").");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("error", "Produit utilise dans des commandes, suppression refusee.");
        }
        return "redirect:" + redirectPath;
    }
}


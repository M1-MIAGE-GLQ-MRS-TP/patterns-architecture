package fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.service;

import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.Product;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.CreateProduct;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.DeleteProduct;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.HasProducts;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.ListProducts;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.spi.Products;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class ProductService implements CreateProduct, DeleteProduct, HasProducts, ListProducts {

    private final Products products;

    public ProductService(Products products) {
        this.products = products;
    }

    @Override
    public Product create(String name, BigDecimal price) {
        Product product = new Product();
        product.setName(name == null ? "" : name.trim());
        product.setPrice(normalize(price));

        if (product.getName().isBlank() || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Produit invalide");
        }

        return products.save(product);
    }

    @Override
    public void delete(Long id) {
        products.deleteById(id);
    }

    @Override
    public boolean hasProducts() {
        return products.count() > 0;
    }

    @Override
    public List<Product> list() {
        return products.findAll();
    }

    private BigDecimal normalize(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}


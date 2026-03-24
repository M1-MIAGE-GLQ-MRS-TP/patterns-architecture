package fr.amu.univ.miage.m1.glq.mrs.bbom.product.infrastructure.config;

import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.CreateProduct;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.DeleteProduct;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.HasProducts;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api.ListProducts;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.service.ProductService;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.spi.Products;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProduitDomainConfiguration {

    @Bean
    ProductService productService(Products products) {
        return new ProductService(products);
    }

    @Bean
    CreateProduct createProduct(ProductService productService) {
        return productService;
    }

    @Bean
    DeleteProduct deleteProduct(ProductService productService) {
        return productService;
    }

    @Bean
    ListProducts listProducts(ProductService productService) {
        return productService;
    }

    @Bean
    HasProducts hasProducts(ProductService productService) {
        return productService;
    }
}


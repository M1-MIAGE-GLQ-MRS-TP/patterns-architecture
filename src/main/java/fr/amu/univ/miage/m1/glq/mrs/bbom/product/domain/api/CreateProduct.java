package fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api;

import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.Product;

import java.math.BigDecimal;

@FunctionalInterface
public interface CreateProduct {

    Product create(String name, BigDecimal price);
}


package fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.api;

import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.Product;

import java.util.List;

@FunctionalInterface
public interface ListProducts {

    List<Product> list();
}


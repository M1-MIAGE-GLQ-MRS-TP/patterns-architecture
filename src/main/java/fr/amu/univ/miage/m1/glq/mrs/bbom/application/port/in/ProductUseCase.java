package fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.in;

import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Product;

import java.math.BigDecimal;
import java.util.List;

public interface ProductUseCase {

    List<Product> listProducts();

    boolean hasProducts();

    Product createProduct(String name, BigDecimal price);

    void deleteProduct(Long id);
}


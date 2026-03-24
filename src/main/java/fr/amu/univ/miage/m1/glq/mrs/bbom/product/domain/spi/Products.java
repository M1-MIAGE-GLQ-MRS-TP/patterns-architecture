package fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.spi;

import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.Product;

import java.util.List;
import java.util.Optional;

public interface Products {

    long count();

    List<Product> findAll();

    List<Product> findAllById(List<Long> ids);

    Optional<Product> findById(Long id);

    Product save(Product product);

    void deleteById(Long id);
}


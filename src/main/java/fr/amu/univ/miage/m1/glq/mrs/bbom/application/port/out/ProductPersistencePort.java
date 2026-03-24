package fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.out;

import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Product;

import java.util.List;

public interface ProductPersistencePort {

    long count();

    List<Product> findAll();

    List<Product> findAllById(List<Long> ids);

    Product save(Product product);

    void deleteById(Long id);
}


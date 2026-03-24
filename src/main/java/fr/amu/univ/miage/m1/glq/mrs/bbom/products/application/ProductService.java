package fr.amu.univ.miage.m1.glq.mrs.bbom.products.application;

import fr.amu.univ.miage.m1.glq.mrs.bbom.products.domain.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductService {
    /**
     * Récupère tous les produits.
     */
    List<Product> findAll();

    /**
     * Récupère un produit par son ID.
     */
    Optional<Product> findById(Long id);

    /**
     * Crée un nouveau produit.
     */
    Product create(String name, BigDecimal price);

    /**
     * Supprime un produit par son ID.
     * @throws org.springframework.dao.DataIntegrityViolationException si le produit est utilisé dans des commandes
     */
    void deleteById(Long id);

    /**
     * Compte le nombre total de produits.
     */
    long count();
}



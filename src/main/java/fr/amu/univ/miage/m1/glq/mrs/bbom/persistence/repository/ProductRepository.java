package fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.repository;

import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for Product persistence.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}


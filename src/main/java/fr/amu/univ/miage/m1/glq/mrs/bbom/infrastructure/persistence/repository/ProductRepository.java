package fr.amu.univ.miage.m1.glq.mrs.bbom.infrastructure.persistence.repository;

import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}



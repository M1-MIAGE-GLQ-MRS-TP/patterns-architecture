package fr.amu.univ.miage.m1.glq.mrs.bbom.products.infrastructure;

import fr.amu.univ.miage.m1.glq.mrs.bbom.products.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}



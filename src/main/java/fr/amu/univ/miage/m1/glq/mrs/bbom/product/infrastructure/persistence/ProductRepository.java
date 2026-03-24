package fr.amu.univ.miage.m1.glq.mrs.bbom.product.infrastructure.persistence;

import fr.amu.univ.miage.m1.glq.mrs.bbom.product.infrastructure.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
}


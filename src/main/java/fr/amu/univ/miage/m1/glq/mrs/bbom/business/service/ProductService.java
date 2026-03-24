package fr.amu.univ.miage.m1.glq.mrs.bbom.business.service;

import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Product business logic.
 */
public interface ProductService {

	List<Product> findAll();

	Optional<Product> findById(Long id);

	Product create(String name, BigDecimal price);

	void delete(Long id);
}



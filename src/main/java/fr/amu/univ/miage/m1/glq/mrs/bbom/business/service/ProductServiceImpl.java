package fr.amu.univ.miage.m1.glq.mrs.bbom.business.service;

import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.entity.Product;
import fr.amu.univ.miage.m1.glq.mrs.bbom.persistence.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/**
 * Service implementation for Product business logic.
 */
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Finds all products.
     */
    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    /**
     * Finds a product by ID.
     */
    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    /**
     * Creates a new product with validation.
     */
    @Override
    public Product create(String name, BigDecimal price) {
        if (name == null || name.trim().isBlank()) {
            throw new IllegalArgumentException("Product name cannot be blank");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Product price must be positive");
        }

        Product product = new Product();
        product.setName(name.trim());
        product.setPrice(normalizePrice(price));
        return productRepository.save(product);
    }

    /**
     * Deletes a product by ID.
     */
    @Override
    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    /**
     * Normalizes price to 2 decimal places (HALF_UP rounding).
     */
    private BigDecimal normalizePrice(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}


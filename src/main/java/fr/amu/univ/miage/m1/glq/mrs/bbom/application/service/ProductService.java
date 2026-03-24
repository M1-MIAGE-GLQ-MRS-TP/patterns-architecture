package fr.amu.univ.miage.m1.glq.mrs.bbom.application.service;

import fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.in.ProductUseCase;
import fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.out.ProductPersistencePort;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ProductService implements ProductUseCase {

    private final ProductPersistencePort productPersistencePort;

    public ProductService(ProductPersistencePort productPersistencePort) {
        this.productPersistencePort = productPersistencePort;
    }

    @Override
    public List<Product> listProducts() {
        return productPersistencePort.findAll();
    }

    @Override
    public boolean hasProducts() {
        return productPersistencePort.count() > 0;
    }

    @Override
    public Product createProduct(String name, BigDecimal price) {
        Product product = new Product();
        product.setName(name == null ? "" : name.trim());
        product.setPrice(normalizePrice(price));
        if (product.getName().isBlank() || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Produit invalide");
        }
        return productPersistencePort.save(product);
    }

    @Override
    public void deleteProduct(Long id) {
        productPersistencePort.deleteById(id);
    }

    private BigDecimal normalizePrice(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}


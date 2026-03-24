package fr.amu.univ.miage.m1.glq.mrs.bbom.infrastructure.adapter.out.persistence;

import fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.out.ProductPersistencePort;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Product;
import fr.amu.univ.miage.m1.glq.mrs.bbom.infrastructure.persistence.repository.ProductRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductPersistenceAdapter implements ProductPersistencePort {

    private final ProductRepository productRepository;

    public ProductPersistenceAdapter(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public long count() {
        return productRepository.count();
    }

    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> findAllById(List<Long> ids) {
        return productRepository.findAllById(ids);
    }

    @Override
    public Product save(Product product) {
        return productRepository.save(product);
    }

    @Override
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }
}



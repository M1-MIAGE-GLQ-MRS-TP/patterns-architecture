package fr.amu.univ.miage.m1.glq.mrs.bbom.product.infrastructure.persistence;

import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.ProductSnapshot;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.spi.ProductCatalog;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.Product;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.domain.spi.Products;
import fr.amu.univ.miage.m1.glq.mrs.bbom.product.infrastructure.persistence.entity.ProductEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ProductJpaAdapter implements Products, ProductCatalog {

    private final ProductRepository productRepository;

    public ProductJpaAdapter(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public long count() {
        return productRepository.count();
    }

    @Override
    public List<Product> findAll() {
        return productRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Product> findAllById(List<Long> ids) {
        return productRepository.findAllById(ids).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Product save(Product product) {
        ProductEntity saved = productRepository.save(toEntity(product));
        return toDomain(saved);
    }

    @Override
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    public List<ProductSnapshot> findByIds(List<Long> ids) {
        return productRepository.findAllById(ids)
                .stream()
                .map(entity -> new ProductSnapshot(entity.getId(), entity.getName(), entity.getPrice()))
                .toList();
    }

    private Product toDomain(ProductEntity entity) {
        Product product = new Product();
        product.setId(entity.getId());
        product.setName(entity.getName());
        product.setPrice(entity.getPrice());
        return product;
    }

    private ProductEntity toEntity(Product product) {
        ProductEntity entity = new ProductEntity();
        entity.setId(product.getId());
        entity.setName(product.getName());
        entity.setPrice(product.getPrice());
        return entity;
    }
}


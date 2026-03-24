package fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.spi;

import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.ProductSnapshot;

import java.util.List;

@FunctionalInterface
public interface ProductCatalog {

    List<ProductSnapshot> findByIds(List<Long> ids);
}


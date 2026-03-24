package fr.amu.univ.miage.m1.glq.mrs.bbom.order.infrastructure.config;

import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.FindOrder;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.ListOrders;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.SaveOrder;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.api.ValidateOrder;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.OrderService;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.spi.Orders;
import fr.amu.univ.miage.m1.glq.mrs.bbom.order.domain.spi.ProductCatalog;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommandeDomainConfiguration {

    @Bean
    OrderService orderService(Orders orders, ProductCatalog productCatalog) {
        return new OrderService(orders, productCatalog);
    }

    @Bean
    ListOrders listOrders(OrderService orderService) {
        return orderService;
    }

    @Bean
    FindOrder findOrder(OrderService orderService) {
        return orderService;
    }

    @Bean
    SaveOrder saveOrder(OrderService orderService) {
        return orderService;
    }

    @Bean
    ValidateOrder validateOrder(OrderService orderService) {
        return orderService;
    }
}


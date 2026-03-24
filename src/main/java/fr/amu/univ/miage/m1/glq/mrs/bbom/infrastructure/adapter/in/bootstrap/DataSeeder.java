package fr.amu.univ.miage.m1.glq.mrs.bbom.infrastructure.adapter.in.bootstrap;

import fr.amu.univ.miage.m1.glq.mrs.bbom.application.port.out.ProductPersistencePort;
import fr.amu.univ.miage.m1.glq.mrs.bbom.domaine.model.Product;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedProducts(ProductPersistencePort productPersistencePort) {
        return args -> {
            if (productPersistencePort.count() > 0) {
                return;
            }

            Faker faker = new Faker(new Locale("fr"));
            for (int i = 0; i < 10; i++) {
                String productType = faker.options().option(
                        "Cahier",
                        "Stylo",
                        "Classeur",
                        "Agenda",
                        "Surligneur",
                        "Ramette papier"
                );
                String tier = faker.options().option("Eco", "Standard", "Pro", "Premium");
                String productName = productType + " " + tier + " " + faker.bothify("##");

                int minimumPrice;
                int maximumPrice;
                switch (productType) {
                    case "Stylo", "Surligneur" -> {
                        minimumPrice = 1;
                        maximumPrice = 6;
                    }
                    case "Cahier", "Agenda" -> {
                        minimumPrice = 3;
                        maximumPrice = 15;
                    }
                    case "Classeur" -> {
                        minimumPrice = 5;
                        maximumPrice = 18;
                    }
                    default -> {
                        minimumPrice = 4;
                        maximumPrice = 12;
                    }
                }

                BigDecimal productPrice = BigDecimal.valueOf(faker.number().randomDouble(2, minimumPrice, maximumPrice))
                        .setScale(2, RoundingMode.HALF_UP);

                Product product = new Product();
                product.setName(productName);
                product.setPrice(productPrice);
                productPersistencePort.save(product);
            }
        };
    }
}



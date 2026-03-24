package fr.amu.univ.miage.m1.glq.mrs.bbom;

import fr.amu.univ.miage.m1.glq.mrs.bbom.model.Product;
import fr.amu.univ.miage.m1.glq.mrs.bbom.repository.ProductRepository;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Big Ball of Mud
 */
@SpringBootApplication
public class BbomApplication {

    public static void main(String[] args) {
        SpringApplication.run(BbomApplication.class, args);
    }

    /**
     * Seeds database with 10 dummy products on startup if empty.
     */
    @Bean
    CommandLineRunner seedProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() > 0) {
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
                productRepository.save(product);
            }
        };
    }

}


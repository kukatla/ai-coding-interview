package com.ecommerce.coupon.config;

import com.ecommerce.coupon.entity.Product;
import com.ecommerce.coupon.entity.User;
import com.ecommerce.coupon.repository.ProductRepository;
import com.ecommerce.coupon.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Seeds sample users and products on startup when the database is empty.
 */
@Component
@Profile("!test")
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public DataSeeder(UserRepository userRepository, ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() == 0) {
            List<User> users = userRepository.saveAll(List.of(
                    new User("Asha", "asha@example.com", "Bangalore", true),
                    new User("Ravi", "ravi@example.com", "Mumbai", false)
            ));
            log.info("Seeded {} users on startup", users.size());
        }

        if (productRepository.count() == 0) {
            List<Product> products = seedProducts();
            log.info("Seeded {} products on startup", products.size());
        }
    }

    private List<Product> seedProducts() {
        return productRepository.saveAll(List.of(
                new Product("Amul Milk", new BigDecimal("60.00"), "amul", "dairy"),
                new Product("Amul Butter", new BigDecimal("250.00"), "amul", "dairy"),
                new Product("Whole Wheat Bread", new BigDecimal("45.00"), "britannia", "bakery"),
                new Product("Amul Pure Ghee", new BigDecimal("650.00"), "amul", "dairy")
        ));
    }
}

package com.java.springboot.ecommerce.seed;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.java.springboot.ecommerce.entity.ProductEntity;
import com.java.springboot.ecommerce.repository.ProductRepository;

@Component
public class ProductSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    public ProductSeeder(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            List<ProductEntity> demoProducts = List.of(
                    new Product(null, "Apple iPhone 15", "Smartphone with A16 chip", "Electronics", 799.0, 4.7, 50),
                    new Product(null, "Samsung Galaxy S24", "Latest Android phone", "Electronics", 699.0, 4.5, 60),
                    new Product(null, "Wooden Study Table", "Solid wood study desk", "Furniture", 249.99, 4.2, 30),
                    new Product(null, "Gaming Mouse", "RGB mouse with high DPI", "Electronics", 49.99, 4.8, 80),
                    new Product(null, "Men's Casual Shirt", "Cotton shirt for daily wear", "Clothing", 19.99, 4.1, 100),
                    new Product(null, "Yoga Mat", "Non-slip mat for exercise", "Fitness", 29.99, 4.6, 120)
            );

            productRepository.saveAll(demoProducts);
            System.out.println("✅ Seeded demo products.");
        } else {
            System.out.println("✔️ Products already exist. Skipping seed.");
        }
    }
}

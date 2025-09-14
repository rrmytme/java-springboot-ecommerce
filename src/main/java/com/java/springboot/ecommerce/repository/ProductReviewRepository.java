package com.java.springboot.ecommerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.java.springboot.ecommerce.entity.ProductEntity;
import com.java.springboot.ecommerce.entity.ProductReviewEntity;
import com.java.springboot.ecommerce.entity.UserEntity;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReviewEntity, Long> {
    // Find all reviews for a given product
    List<ProductReviewEntity> findByProduct(ProductEntity product);
    // Optional: Find all reviews by a specific user
    List<ProductReviewEntity> findByUser(UserEntity user);
    // Optional: Find review by product and user (e.g., to prevent multiple reviews per product by same user)
    ProductReviewEntity findByProductAndUser(ProductEntity product, UserEntity user);
}

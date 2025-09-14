package com.java.springboot.ecommerce.specification;

import org.springframework.data.jpa.domain.Specification;
import com.java.springboot.ecommerce.entity.ProductEntity;

public class ProductSpecification {

    public static Specification<ProductEntity> hasCategory(String category) {
        return (root, query, cb) -> category == null ? null : cb.equal(root.get("category"), category);
    }

    public static Specification<ProductEntity> priceBetween(Double min, Double max) {
        return (root, query, cb) -> {
            if (min == null && max == null) return null;
            if (min == null) return cb.lessThanOrEqualTo(root.get("price"), max);
            if (max == null) return cb.greaterThanOrEqualTo(root.get("price"), min);
            return cb.between(root.get("price"), min, max);
        };
    }

    public static Specification<ProductEntity> ratingGreaterThan(Double rating) {
        return (root, query, cb) -> rating == null ? null : cb.greaterThanOrEqualTo(root.get("ratings"), rating);
    }

    public static Specification<ProductEntity> searchKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isEmpty()) return null;
            String likePattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), likePattern),
                    cb.like(cb.lower(root.get("description")), likePattern)
            );
        };
    }

    public static Specification<ProductEntity> hasNameOrDescriptionLike(String query) {
        return (root, cq, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), "%" + query.toLowerCase() + "%"),
                cb.like(cb.lower(root.get("description")), "%" + query.toLowerCase() + "%")
        );
    }

    public static Specification<ProductEntity> hasMinPrice(Double minPrice) {
        return (root, cq, cb) -> cb.greaterThanOrEqualTo(root.get("price"), minPrice);
    }

    public static Specification<ProductEntity> hasMaxPrice(Double maxPrice) {
        return (root, cq, cb) -> cb.lessThanOrEqualTo(root.get("price"), maxPrice);
    }

    public static Specification<ProductEntity> hasRatings(Double ratings) {
        return (root, cq, cb) -> cb.greaterThanOrEqualTo(root.get("ratings"), ratings);
    }
}

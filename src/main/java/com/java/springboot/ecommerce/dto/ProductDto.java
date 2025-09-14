package com.java.springboot.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {
    private Long id;
    private String name;
    private Double price;
    private String description;
    private Double ratings;
    private String category;
    private String seller;
    private Integer stock;
    private Integer numOfReviews;
    private List<ProductImageDto> images;
    private List<ProductReviewDto> reviews;
}

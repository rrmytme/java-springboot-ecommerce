package com.java.springboot.ecommerce.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.java.springboot.ecommerce.dto.ProductDto;
import com.java.springboot.ecommerce.dto.ProductImageDto;
import com.java.springboot.ecommerce.dto.ProductReviewDto;
import com.java.springboot.ecommerce.entity.ProductEntity;
import com.java.springboot.ecommerce.entity.ProductImageEntity;
import com.java.springboot.ecommerce.entity.ProductReviewEntity;
import com.java.springboot.ecommerce.entity.UserEntity;
import com.java.springboot.ecommerce.exception.ResourceNotFoundException;
import com.java.springboot.ecommerce.repository.ProductRepository;
import com.java.springboot.ecommerce.repository.ProductReviewRepository;
import com.java.springboot.ecommerce.repository.UserRepository;
import com.java.springboot.ecommerce.specification.ProductSpecification;

@Service
public class ProductService {
    private final ProductRepository productRepo;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ProductReviewRepository reviewRepo;

    public ProductService(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    public List<ProductDto> getAllProducts() {
        List<ProductEntity> products = productRepo.findAll();
        return products.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public ProductDto getProductById(Long id) {
        return productRepo.findById(id).map(this::convertToDto)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

//    public List<ProductEntity> filterProducts(String category, Double minPrice, Double maxPrice, Double rating,
//                                        String keyword) {
//        Specification<ProductEntity> spec = Specification.where(ProductSpecification.hasCategory(category))
//                .and(ProductSpecification.priceBetween(minPrice, maxPrice))
//                .and(ProductSpecification.ratingGreaterThan(rating)).and(ProductSpecification.searchKeyword(keyword));
//
//        return productRepo.findAll(spec);
//    }

    public List<ProductEntity> filterProducts(String category, Double minPrice, Double maxPrice, Double rating, String keyword) {
        Specification<ProductEntity> spec =
                ProductSpecification.hasCategory(category)
                        .and(ProductSpecification.priceBetween(minPrice, maxPrice))
                        .and(ProductSpecification.ratingGreaterThan(rating))
                        .and(ProductSpecification.searchKeyword(keyword));

        return productRepo.findAll(spec);
    }


    // -------------------------------
    // Entity -> DTO Mapping
    // -------------------------------
    public ProductDto convertToDto(ProductEntity product) {
        ProductDto dto = new ProductDto();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setDescription(product.getDescription());
        dto.setRatings(product.getRatings());
        dto.setCategory(product.getCategory());
        dto.setSeller(product.getSeller());
        dto.setStock(product.getStock());
        dto.setNumOfReviews(product.getNumOfReviews());

        List<ProductImageDto> imageDtos = product.getImages().stream().map(image -> {
            ProductImageDto imageDto = new ProductImageDto();
            imageDto.setPublicId(image.getPublicId());
            imageDto.setUrl(image.getUrl());
            return imageDto;
        }).collect(Collectors.toList());

        List<ProductReviewDto> reviewDtos = product.getReviews().stream().map(review -> {
            ProductReviewDto reviewDto = new ProductReviewDto();
            reviewDto.setName(review.getUser().getName());
            reviewDto.setRating(review.getRating());
            reviewDto.setComment(review.getComment());
            return reviewDto;
        }).collect(Collectors.toList());

        dto.setImages(imageDtos);
        dto.setReviews(reviewDtos);

        return dto;
    }

    // -------------------------------
    // DTO -> Entity Mapping (optional)
    // -------------------------------
    public ProductEntity convertToEntity(ProductDto dto) {
        ProductDto product = new ProductDto();

        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setDescription(dto.getDescription());
        product.setRatings(dto.getRatings() != null ? dto.getRatings() : 0.0);
        product.setCategory(dto.getCategory());
        product.setSeller(dto.getSeller());
        product.setStock(dto.getStock());
        product.setNumOfReviews(dto.getNumOfReviews() != null ? dto.getNumOfReviews() : 0);

        List<ProductImageDto> images = dto.getImages() != null ? dto.getImages().stream().map(imageDto -> {
            ProductImageDto img = new ProductImageDto();
            img.setPublicId(imageDto.getPublicId());
            img.setUrl(imageDto.getUrl());
            return img;
        }).collect(Collectors.toList()) : new ArrayList<>();


        product.setImages(images);

        return new ProductEntity();
    }

    public Page<ProductDto> searchProducts(String query, String category, Double minPrice, Double maxPrice,
                                           Double ratings, String sort, String order, int page, int size) {

        Specification<ProductEntity> spec = Specification.where(null);

        if (query != null && !query.isEmpty()) {
            spec = spec.and(ProductSpecification.hasNameOrDescriptionLike(query));
        }
        if (category != null) {
            spec = spec.and(ProductSpecification.hasCategory(category));
        }
        if (minPrice != null) {
            spec = spec.and(ProductSpecification.hasMinPrice(minPrice));
        }
        if (maxPrice != null) {
            spec = spec.and(ProductSpecification.hasMaxPrice(maxPrice));
        }
        if (ratings != null) {
            spec = spec.and(ProductSpecification.hasRatings(ratings));
        }

        Sort.Direction direction = "desc".equalsIgnoreCase(order) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sortOrder = Sort.by(direction, sort != null ? sort : "id");

        Pageable pageable = PageRequest.of(page, size, sortOrder);

        return productRepo.findAll(spec, pageable).map(this::convertToDto);
    }

    public ProductDto createProduct(ProductDto dto) {
        ProductEntity product = convertToEntity(dto);
        return convertToDto(productRepo.save(product));
    }

    public ProductDto updateProduct(Long id, ProductDto dto) {
        ProductEntity existingProduct = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        // Update simple fields only if they are not null
        if (dto.getName() != null)
            existingProduct.setName(dto.getName());
        if (dto.getPrice() != null)
            existingProduct.setPrice(dto.getPrice());
        if (dto.getDescription() != null)
            existingProduct.setDescription(dto.getDescription());
        if (dto.getRatings() != null)
            existingProduct.setRatings(dto.getRatings());
        if (dto.getCategory() != null)
            existingProduct.setCategory(dto.getCategory());
        if (dto.getSeller() != null)
            existingProduct.setSeller(dto.getSeller());
        if (dto.getStock() != null)
            existingProduct.setStock(dto.getStock());
        if (dto.getNumOfReviews() != null)
            existingProduct.setNumOfReviews(dto.getNumOfReviews());

        // Replace images if new ones are provided
        if (dto.getImages() != null) {
            existingProduct.getImages().clear();
            List<ProductImageDto> newImages = dto.getImages().stream().map(imgDto -> {
                ProductImageDto img = new ProductImageDto();
                img.setPublicId(imgDto.getPublicId());
                img.setUrl(imgDto.getUrl());
                return img;
            }).toList();
            existingProduct.getImages().addAll(newImages);
        }

        ProductEntity updated = productRepo.save(existingProduct);
        return convertToDto(updated);
    }

    public void deleteProduct(Long id) {
        ProductEntity product = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        productRepo.delete(product);
    }

    public void addReview(Long productId, ProductReviewDto dto, String email) {
        ProductEntity product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ProductReviewEntity review = new ProductReviewEntity();
        review.setRating(dto.getRating());
        review.setComment(dto.getComment());
        review.setProduct(product);
        review.setUser(user); // 👈 Set the logged-in user

        reviewRepo.save(review);
    }
}

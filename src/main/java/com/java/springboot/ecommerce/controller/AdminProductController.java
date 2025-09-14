package com.java.springboot.ecommerce.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.java.springboot.ecommerce.dto.ProductDto;
import com.java.springboot.ecommerce.dto.ProductImageDto;
import com.java.springboot.ecommerce.service.ProductService;

import io.jsonwebtoken.io.IOException;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    @Autowired private ProductService productService;
    @Autowired
    private ObjectMapper objectMapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDto> createProduct(
            @RequestPart("product") String productJson,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) throws IOException, java.io.IOException {

        List<ProductImageDto> imageList = new ArrayList<>();
        ProductDto productDto = objectMapper.readValue(productJson, ProductDto.class);

        if (images != null) {
            for (MultipartFile file : images) {
                if (file.isEmpty()) continue;

                String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
                Path uploadPath = Paths.get("uploads/products");

                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                Path filePath = uploadPath.resolve(fileName);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                ProductImageDto imgDto = new ProductImageDto();
                imgDto.setPublicId(fileName);
                imgDto.setUrl("/uploads/products/" + fileName);
                imageList.add(imgDto);
            }

            productDto.setImages(imageList);
        }

        ProductDto saved = productService.createProduct(productDto);
        return ResponseEntity.ok(saved);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long id,
            @RequestPart("product") String productJson,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) throws IOException, java.io.IOException {

        List<ProductImageDto> imageList = new ArrayList<>();
        ProductDto productDto = objectMapper.readValue(productJson, ProductDto.class);

        if (images != null) {
            for (MultipartFile file : images) {
                if (file.isEmpty()) continue;

                String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
                Path uploadPath = Paths.get("uploads/products");

                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                Path filePath = uploadPath.resolve(fileName);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                ProductImageDto imgDto = new ProductImageDto();
                imgDto.setPublicId(fileName);
                imgDto.setUrl("/uploads/products/" + fileName);
                imageList.add(imgDto);
            }

            productDto.setImages(imageList); // Replace existing images — or merge if needed
        }

        ProductDto updated = productService.updateProduct(id, productDto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}

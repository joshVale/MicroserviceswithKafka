package com.microservices.product.service;

import com.microservices.product.dto.ProductDto;

import java.util.List;

public interface ProductService {
    ProductDto createProduct(ProductDto productDto);
    ProductDto getProductById(Long id);
    List<ProductDto> getAllProducts();
    List<ProductDto> getProductsByCategory(String category);
    List<ProductDto> searchProductsByName(String name);
    ProductDto updateProduct(Long id, ProductDto productDto);
    ProductDto updateStock(Long id, Integer stock);
    void deleteProduct(Long id);
}

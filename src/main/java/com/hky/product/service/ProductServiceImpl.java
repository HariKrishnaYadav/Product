package com.hky.product.service;

import com.hky.product.constants.AppConstants;
import com.hky.product.dto.ProductRequest;
import com.hky.product.dto.ProductResponse;
import com.hky.product.entity.Product;
import com.hky.product.exception.ResourceNotFoundException;
import com.hky.product.repository.ProductRepository;
import com.hky.product.util.GenericMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;
    private final GenericMapper mapper;

    private ProductResponse convertToDto(Product product) {
        return mapper.mapToDto(product, ProductResponse.class);
    }

    private Product convertToEntity(ProductRequest request) {
        return mapper.mapToEntity(request, Product.class);
    }

    @Override
    public ProductResponse save(ProductRequest request) {

        log.info("Creating new product. Name: {}, Category: {}", request.getName(), request.getCategory());

        Product product = convertToEntity(request);
        Product savedProduct = repository.save(product);

        log.info("Product created successfully with Id: {}", savedProduct.getId());

        return convertToDto(savedProduct);
    }

    @Override
    public ProductResponse getById(String id) {

        log.info("Fetching product with id: {}", id);

        Product product = repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Product not found with id: {}", id);
                    return new ResourceNotFoundException(AppConstants.PRODUCT_NOT_FOUND);
                });

        log.info("Product fetched successfully with id: {}", id);

        return convertToDto(product);
    }
    @Override
    public List<ProductResponse> getAll() {

        log.info("Fetching all products.");

        List<ProductResponse> products = repository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();

        log.info("Successfully fetched {} products.", products.size());

        return products;
    }

    @Override
    public ProductResponse update(String id, ProductRequest request) {

        log.info("Updating product with Id: {}", id);

        repository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found for update. Id: {}", id);
                    return new RuntimeException(AppConstants.PRODUCT_NOT_FOUND);
                });

        Product updatedProduct = convertToEntity(request);

        Product savedProduct = repository.save(updatedProduct);

        log.info("Product updated successfully. Id: {}", id);

        return convertToDto(savedProduct);
    }

    @Override
    public void delete(String id) {

        log.info("Deleting product with Id: {}", id);

        Product product = repository.findById(id)
                .orElseThrow(() -> {
                    log.error("Product not found for deletion. Id: {}", id);
                    return new RuntimeException(AppConstants.PRODUCT_NOT_FOUND);
                });

        repository.delete(product);

        log.info("Product deleted successfully. Id: {}", id);
    }
}
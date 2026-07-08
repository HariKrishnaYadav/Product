package com.hky.product.service;

import com.hky.product.constants.AppConstants;
import com.hky.product.dto.ProductRequest;
import com.hky.product.dto.ProductResponse;
import com.hky.product.entity.Product;
import com.hky.product.exception.ResourceNotFoundException;
import com.hky.product.repository.ProductRepository;
import com.hky.product.util.GenericMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;
    private final GenericMapper mapper;

    @Override
    public ProductResponse save(ProductRequest request) {

        log.info("Creating product. Name={}, Category={}",
                request.getName(), request.getCategory());

        Product savedProduct = repository.save(convertToEntity(request));

        log.info("Product created successfully. Id={}", savedProduct.getId());

        return convertToDto(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(String id) {

        log.info("Fetching product. Id={}", id);

        Product product = findProductById(id);

        log.info("Product fetched successfully. Id={}", id);

        return convertToDto(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {

        log.info("Fetching all products.");

        List<ProductResponse> response = repository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();

        log.info("Fetched {} products successfully.", response.size());

        return response;
    }

    @Override
    public ProductResponse update(String id, ProductRequest request) {

        log.info("Updating product. Id={}", id);

        Product existingProduct = findProductById(id);

        updateProductFields(existingProduct, request);

        Product updatedProduct = repository.save(existingProduct);

        log.info("Product updated successfully. Id={}", id);

        return convertToDto(updatedProduct);
    }

    @Override
    public void delete(String id) {

        log.info("Deleting product. Id={}", id);

        Product product = findProductById(id);

        repository.delete(product);

        log.info("Product deleted successfully. Id={}", id);
    }

    /**
     * Fetch product or throw ResourceNotFoundException.
     */
    private Product findProductById(String id) {

        return repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Product not found. Id={}", id);
                    return new ResourceNotFoundException(AppConstants.PRODUCT_NOT_FOUND);
                });
    }

    /**
     * Update mutable fields only.
     */
    private void updateProductFields(Product product, ProductRequest request) {

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setCategory(request.getCategory());
    }

    private ProductResponse convertToDto(Product product) {
        return mapper.mapToDto(product, ProductResponse.class);
    }

    private Product convertToEntity(ProductRequest request) {
        return mapper.mapToEntity(request, Product.class);
    }
}
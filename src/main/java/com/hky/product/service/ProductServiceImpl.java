package com.hky.product.service;

import com.hky.product.constants.AppConstants;
import com.hky.product.dto.ProductRequest;
import com.hky.product.dto.ProductResponse;
import com.hky.product.entity.Product;
import com.hky.product.repository.ProductRepository;
import com.hky.product.util.GenericMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Autowired
    private GenericMapper mapper;

    public ProductResponse convertToDto(Product product) {
        return mapper.mapToDto(product, ProductResponse.class);
    }

    public Product convertToEntity(ProductRequest dto) {
        return mapper.mapToEntity(dto, Product.class);
    }


    @Override
    public ProductResponse save(ProductRequest request) {

        Product response = repository.save(convertToEntity(request));

        return convertToDto(response);
    }

    @Override
    public ProductResponse getById(String id) {
        Product response = repository.findById(id)
                .orElseThrow(() -> new RuntimeException(AppConstants.PRODUCT_NOT_FOUND));

        return  convertToDto(response);
    }

    @Override
    public List<ProductResponse> getAll() {
        return repository.findAll().stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public ProductResponse update(String id, ProductRequest request) {

        Product existingProduct = repository.findById(id)
                .orElseThrow(() -> new RuntimeException(AppConstants.PRODUCT_NOT_FOUND));

        Product response = repository.save(convertToEntity(request));
        return convertToDto(response);
    }

    @Override
    public void delete(String id) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new RuntimeException(AppConstants.PRODUCT_NOT_FOUND));

        repository.delete(product);
    }
}
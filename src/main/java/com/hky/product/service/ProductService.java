package com.hky.product.service;

import com.hky.product.dto.ProductRequest;
import com.hky.product.dto.ProductResponse;
import com.hky.product.entity.Product;

import java.util.List;

public interface ProductService {

    ProductResponse save(ProductRequest request);

    ProductResponse getById(String id);

    List<ProductResponse> getAll();

    ProductResponse update(String id, ProductRequest request);

    void delete(String id);
}
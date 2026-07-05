package com.hky.product.controller;



import com.hky.product.constants.ResponseCodes;
import com.hky.product.dto.ProductRequest;
import com.hky.product.constants.AppConstants;
import com.hky.product.dto.ProductResponse;
import com.hky.product.entity.Product;
import com.hky.product.response.ApiResponse;
import com.hky.product.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@Slf4j
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@RequestBody ProductRequest request, HttpServletRequest httpServletRequest) {
        log.info("Create product request received: {}", request);

        ProductResponse response = service.save(request);

        log.info("Product created successfully with id: {}", response.getId());

        ApiResponse<ProductResponse> apiResponse =
                ApiResponse.<ProductResponse>builder()
                        .success(true)
                        .message("User created successfully")
                        .responseCode(ResponseCodes.PRODUCT_CREATED)
                        .data(response)
                        .path(httpServletRequest.getRequestURI())
                        .build();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apiResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(
            @PathVariable String id,
            HttpServletRequest httpServletRequest) {

        log.info("Fetching product by id: {}", id);

        ProductResponse response = service.getById(id);

        ApiResponse<ProductResponse> apiResponse =
                ApiResponse.<ProductResponse>builder()
                        .success(true)
                        .message(AppConstants.PRODUCT_FETCHED)
                        .responseCode(ResponseCodes.PRODUCT_SUCCESS)
                        .data(response)
                        .path(httpServletRequest.getRequestURI())
                        .build();

        return ResponseEntity.ok(apiResponse);
    }
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts(
            HttpServletRequest httpServletRequest) {

        log.info("Fetching all products");

        List<ProductResponse> response = service.getAll();

        ApiResponse<List<ProductResponse>> apiResponse =
                ApiResponse.<List<ProductResponse>>builder()
                        .success(true)
                        .message(AppConstants.PRODUCT_LIST_FETCHED)
                        .responseCode(ResponseCodes.PRODUCT_SUCCESS)
                        .data(response)
                        .path(httpServletRequest.getRequestURI())
                        .build();

        return ResponseEntity.ok(apiResponse);
    }
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable String id,
            @RequestBody ProductRequest request,
            HttpServletRequest httpServletRequest) {

        log.info("Updating product with id: {}", id);

        ProductResponse response = service.update(id, request);

        ApiResponse<ProductResponse> apiResponse =
                ApiResponse.<ProductResponse>builder()
                        .success(true)
                        .message(AppConstants.PRODUCT_UPDATED)
                        .responseCode(ResponseCodes.PRODUCT_UPDATED)
                        .data(response)
                        .path(httpServletRequest.getRequestURI())
                        .build();

        return ResponseEntity.ok(apiResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteProduct(
            @PathVariable String id,
            HttpServletRequest httpServletRequest) {

        log.info("Deleting product with id: {}", id);

        service.delete(id);

        ApiResponse<String> apiResponse =
                ApiResponse.<String>builder()
                        .success(true)
                        .message(AppConstants.PRODUCT_DELETED)
                        .responseCode(ResponseCodes.PRODUCT_DELETED)
                        .data(id)
                        .path(httpServletRequest.getRequestURI())
                        .build();

        return ResponseEntity.ok(apiResponse);
    }
}
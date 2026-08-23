package com.ecom.product.service.product;

import com.ecom.product.dto.product.ProductCreateRequest;
import com.ecom.product.dto.product.ProductResponse;
import com.ecom.product.dto.product.ProductUpdateRequest;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

public interface ProductServer {
    List<ProductResponse> getAllProducts();
    ProductResponse createProduct(ProductCreateRequest productCreateRequest);
    Optional<ProductResponse> getProductById(Long productId);

    @Transactional
    ProductResponse updateProduct(Long id, ProductUpdateRequest productUpdateRequest);

    @Transactional
    Boolean deleteProduct(Long id);
}

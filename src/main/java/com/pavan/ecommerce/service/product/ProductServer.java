package com.pavan.ecommerce.service.product;

import com.pavan.ecommerce.dto.product.ProductCreateRequest;
import com.pavan.ecommerce.dto.product.ProductResponse;
import com.pavan.ecommerce.dto.product.ProductUpdateRequest;
import jakarta.transaction.Transactional;

import java.util.List;

public interface ProductServer {
    List<ProductResponse> getAllProducts();
    ProductResponse createProduct(ProductCreateRequest productCreateRequest);

    @Transactional
    ProductResponse updateProduct(Long id, ProductUpdateRequest productUpdateRequest);

    @Transactional
    Boolean deleteProduct(Long id);
}

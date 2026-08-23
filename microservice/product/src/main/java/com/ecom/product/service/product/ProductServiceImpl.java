package com.ecom.product.service.product;

import com.ecom.product.dto.product.ProductCreateRequest;
import com.ecom.product.dto.product.ProductResponse;
import com.ecom.product.dto.product.ProductUpdateRequest;
import com.ecom.product.model.Product;
import com.ecom.product.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductServer {

    private final ProductRepository productRepository;

    @Override
    public List<ProductResponse> getAllProducts() {
        List<Product> products = productRepository.findByActiveTrue();

        return products.stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ProductResponse createProduct(ProductCreateRequest productCreateRequest) {

        Product newProduct = Product.builder()
                .name(productCreateRequest.getName())
                .description(productCreateRequest.getDescription())
                .stockQuantity(productCreateRequest.getStockQuantity())
                .price(productCreateRequest.getPrice())
                .imageUrl(productCreateRequest.getImageUrl())
                .category(productCreateRequest.getCategory())
                .build();

        newProduct =  productRepository.save(newProduct);
        return mapToProductResponse(newProduct);
    }

    @Override
    public Optional<ProductResponse> getProductById(Long productId) {
        return productRepository.findByIdAndActiveTrue(productId).map(this::mapToProductResponse);
    }

    @Transactional
    @Override
    public ProductResponse updateProduct(Long id, ProductUpdateRequest productUpdateRequest) {
        Product existingProduct = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product not found with id " + id));

        setIsNotNull(productUpdateRequest.getName(), existingProduct::setName);
        setIsNotNull(productUpdateRequest.getDescription(), existingProduct::setDescription);
        setIsNotNull(productUpdateRequest.getStockQuantity(), existingProduct::setStockQuantity);
        setIsNotNull(productUpdateRequest.getPrice(), existingProduct::setPrice);
        setIsNotNull(productUpdateRequest.getImageUrl(), existingProduct::setImageUrl);
        setIsNotNull(productUpdateRequest.getCategory(), existingProduct::setCategory);
        setIsNotNull(productUpdateRequest.getActive(), existingProduct::setActive);

        return mapToProductResponse(existingProduct);
    }

    @Transactional
    @Override
    public Boolean deleteProduct(Long id) {
       return productRepository.findById(id)
               .map(product -> {
                   product.setActive(false);
                   productRepository.save(product);
                   return true;
               }).orElse(false);
    }

    private ProductResponse mapToProductResponse(Product newProduct) {
        return ProductResponse.builder()
                .id(newProduct.getId())
                .name(newProduct.getName())
                .description(newProduct.getDescription())
                .stockQuantity(newProduct.getStockQuantity())
                .price(newProduct.getPrice())
                .category(newProduct.getCategory())
                .createdDate(newProduct.getCreatedDate())
                .updatedDate(newProduct.getUpdatedDate())
                .active(newProduct.getActive())
                .imageUrl(newProduct.getImageUrl())
                .build();
    }

    private  <T> void setIsNotNull(T value, Consumer<T> setter){
        if(value != null){
            setter.accept(value);
        }
    }

}

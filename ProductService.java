package com.tanlinh.shopease.services;
import com.tanlinh.shopease.dto.ProductDto;
import com.tanlinh.shopease.entities.Product;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    Product addProduct(ProductDto product);

    Page<ProductDto> getAllProducts(UUID categoryId, UUID typeId, String search, Pageable pageable);

    ProductDto getProductBySlug(String slug);

    ProductDto getProductById(UUID id);

    Product updateProduct(ProductDto productDto, UUID id);

    Product fetchProductById(UUID id) throws Exception;

    void deleteProduct(UUID id);
}

package com.tanlinh.shopease.services.impls;
import com.tanlinh.shopease.services.ProductService;
import com.tanlinh.shopease.specification.ProductSpecification;
import com.tanlinh.shopease.dto.ProductDto;
import com.tanlinh.shopease.entities.Product;
import com.tanlinh.shopease.exceptions.ResourceNotFoundEx;
import com.tanlinh.shopease.mapper.ProductMapper;
import com.tanlinh.shopease.repositories.ProductRepository;
import com.tanlinh.shopease.services.CategoryService;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductMapper productMapper;


    @Override
    public Product addProduct(ProductDto productDto) {
        Product product = productMapper.mapToProductEntity(productDto);
        return productRepository.save(product);
    }

    @Override
    public Page<ProductDto> getAllProducts(UUID categoryId, UUID typeId, String search, Pageable pageable) {
        Specification<Product> productSpecification = Specification.where(null);

        if (categoryId != null) {
            productSpecification = productSpecification.and(ProductSpecification.hasCategoryId(categoryId));
        }
        if (typeId != null) {
            productSpecification = productSpecification.and(ProductSpecification.hasCategoryTypeId(typeId));
        }
        if (search != null && !search.trim().isEmpty()) {
            productSpecification = productSpecification.and(ProductSpecification.hasSearchKeyword(search));
        }

        Page<Product> productPage = productRepository.findAll(productSpecification, pageable);
        return productPage.map(product -> {
            ProductDto productDto = productMapper.mapProductToDto(product);
            productDto.setCategoryId(product.getCategory().getId());
            productDto.setCategoryTypeId(product.getCategoryType().getId());
            productDto.setVariants(productMapper.mapProductVariantListToDto(product.getProductVariants()));
            productDto.setProductResources(productMapper.mapProductResourcesListDto(product.getResources()));
            return productDto;
        });
    }

    @Override
    public ProductDto getProductBySlug(String slug) {
        Product product= productRepository.findBySlug(slug);
        if(null == product){
            throw new ResourceNotFoundEx("Product Not Found!");
        }
        ProductDto productDto = productMapper.mapProductToDto(product);
        productDto.setCategoryId(product.getCategory().getId());
        productDto.setCategoryTypeId(product.getCategoryType().getId());
        productDto.setVariants(productMapper.mapProductVariantListToDto(product.getProductVariants()));
        productDto.setProductResources(productMapper.mapProductResourcesListDto(product.getResources()));
        return productDto;
    }

    @Override
    public ProductDto getProductById(UUID id) {
        Product product= productRepository.findById(id).orElseThrow(()-> new ResourceNotFoundEx("Product Not Found!"));
        ProductDto productDto = productMapper.mapProductToDto(product);
        productDto.setCategoryId(product.getCategory().getId());
        productDto.setCategoryTypeId(product.getCategoryType().getId());
        productDto.setVariants(productMapper.mapProductVariantListToDto(product.getProductVariants()));
        productDto.setProductResources(productMapper.mapProductResourcesListDto(product.getResources()));
        return productDto;
    }

    @Override
    public Product updateProduct(ProductDto productDto, UUID id) {
        Product product= productRepository.findById(id).orElseThrow(()-> new ResourceNotFoundEx("Product Not Found!"));
        productDto.setId(product.getId());
        return productRepository.save(productMapper.mapToProductEntity(productDto));
    }

    @Override
    public Product fetchProductById(UUID id) throws Exception {
        return productRepository.findById(id).orElseThrow(BadRequestException::new);
    }

    @Override
    public void deleteProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundEx("Product not found with id: " + id));
        productRepository.delete(product);
    }
}

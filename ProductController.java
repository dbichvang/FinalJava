package com.tanlinh.shopease.controllers;
import com.tanlinh.shopease.dto.ProductDto;
import com.tanlinh.shopease.entities.Product;
import com.tanlinh.shopease.services.ProductService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService){
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<?> getAllProducts(
            @RequestParam(required = false, name = "categoryId", value = "categoryId") UUID categoryId,
            @RequestParam(required = false, name = "typeId", value = "typeId") UUID typeId,
            @RequestParam(required = false) String slug,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt,desc") String[] sort,
            HttpServletResponse response) {

        // Xử lý lấy một sản phẩm theo slug
        if (StringUtils.hasText(slug)) {
            ProductDto productDto = productService.getProductBySlug(slug);
            List<ProductDto> productList = new ArrayList<>();
            productList.add(productDto);
            response.setHeader("Content-Range", "items 0-0/1");
            return new ResponseEntity<>(productList, HttpStatus.OK);
        }

        // Xử lý danh sách sản phẩm với phân trang, lọc và tìm kiếm
        Sort.Direction direction = Sort.Direction.fromString(sort[1]);
        Sort sortBy = Sort.by(direction, sort[0]);
        Pageable pageable = PageRequest.of(page, size, sortBy);

        Page<ProductDto> productPage = productService.getAllProducts(categoryId, typeId, search, pageable);

        // Thiết lập header Content-Range cho phân trang
        long start = productPage.getPageable().getOffset();
        long end = start + productPage.getNumberOfElements() - 1;
        long total = productPage.getTotalElements();
        response.setHeader("Content-Range", String.format("items %d-%d/%d", start, end, total));

        return new ResponseEntity<>(productPage.getContent(), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable UUID id){
        ProductDto productDto = productService.getProductById(id);
        return new ResponseEntity<>(productDto, HttpStatus.OK);
    }

    //   create Product
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody ProductDto productDto){
        Product product = productService.addProduct(productDto);
        return new ResponseEntity<>(product,HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@RequestBody ProductDto productDto,@PathVariable UUID id){
        Product product = productService.updateProduct(productDto,id);
        return new ResponseEntity<>(product,HttpStatus.OK);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID id) {
        productService.deleteProduct(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

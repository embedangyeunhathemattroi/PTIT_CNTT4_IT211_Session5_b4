package com.example.ss5b4.controller;

import com.example.ss5b4.model.dto.response.ApiDataResponse;
import com.example.ss5b4.model.entity.Product;
import com.example.ss5b4.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    // 1. GET /products : Lấy danh sách sản phẩm
    @GetMapping
    public ResponseEntity<ApiDataResponse<List<Product>>> getAllProducts() {
        List<Product> products = productRepository.findAll();

        ApiDataResponse<List<Product>> response = ApiDataResponse.<List<Product>>builder()
                .success(true)
                .message("Lấy danh sách sản phẩm thành công")
                .data(products)
                .httpStatus(HttpStatus.OK)
                .build();

        return ResponseEntity.ok(response);
    }

    // 2. GET /products/{id} : Lấy chi tiết sản phẩm
    @GetMapping("/{id}")
    public ResponseEntity<ApiDataResponse<Product>> getProductById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(product -> {
                    ApiDataResponse<Product> response = ApiDataResponse.<Product>builder()
                            .success(true)
                            .message("Tìm thấy sản phẩm có ID: " + id)
                            .data(product)
                            .httpStatus(HttpStatus.OK)
                            .build();
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    ApiDataResponse<Product> response = ApiDataResponse.<Product>builder()
                            .success(false)
                            .message("Không tìm thấy sản phẩm có ID: " + id)
                            .data(null)
                            .httpStatus(HttpStatus.NOT_FOUND)
                            .build();
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }

    // 3. POST /products : Thêm mới sản phẩm
    @PostMapping
    public ResponseEntity<ApiDataResponse<Product>> createProduct(@RequestBody Product product) {
        Product savedProduct = productRepository.save(product);

        ApiDataResponse<Product> response = ApiDataResponse.<Product>builder()
                .success(true)
                .message("Thêm mới sản phẩm thành công")
                .data(savedProduct)
                .httpStatus(HttpStatus.CREATED)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 4. PUT /products/{id} : Cập nhật toàn bộ sản phẩm
    @PutMapping("/{id}")
    public ResponseEntity<ApiDataResponse<Product>> updateProductFull(
            @PathVariable Long id,
            @RequestBody Product productDetails) {

        // Kiểm tra tính hợp lệ dữ liệu của phương thức PUT
        if (productDetails.getName() == null || productDetails.getName().trim().isEmpty()
                || productDetails.getPrice() == null) {
            ApiDataResponse<Product> errorResponse = ApiDataResponse.<Product>builder()
                    .success(false)
                    .message("Lỗi: Phương thức PUT yêu cầu nhập đầy đủ cả tên (name) và giá (price)")
                    .data(null)
                    .httpStatus(HttpStatus.BAD_REQUEST)
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }

        return productRepository.findById(id)
                .map(existingProduct -> {
                    existingProduct.setName(productDetails.getName());
                    existingProduct.setPrice(productDetails.getPrice());

                    Product updatedProduct = productRepository.save(existingProduct);

                    ApiDataResponse<Product> response = ApiDataResponse.<Product>builder()
                            .success(true)
                            .message("Cập nhật toàn bộ sản phẩm thành công")
                            .data(updatedProduct)
                            .httpStatus(HttpStatus.OK)
                            .build();
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    ApiDataResponse<Product> response = ApiDataResponse.<Product>builder()
                            .success(false)
                            .message("Không tìm thấy sản phẩm có ID: " + id)
                            .data(null)
                            .httpStatus(HttpStatus.NOT_FOUND)
                            .build();
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }

    // 5. PATCH /products/{id} : Cập nhật một phần sản phẩm
    @PatchMapping("/{id}")
    public ResponseEntity<ApiDataResponse<Product>> updateProductPartial(
            @PathVariable Long id,
            @RequestBody Product productDetails) {

        return productRepository.findById(id)
                .map(existingProduct -> {
                    if (productDetails.getName() != null && !productDetails.getName().trim().isEmpty()) {
                        existingProduct.setName(productDetails.getName());
                    }
                    if (productDetails.getPrice() != null) {
                        existingProduct.setPrice(productDetails.getPrice());
                    }

                    Product updatedProduct = productRepository.save(existingProduct);

                    ApiDataResponse<Product> response = ApiDataResponse.<Product>builder()
                            .success(true)
                            .message("Cập nhật một phần sản phẩm thành công")
                            .data(updatedProduct)
                            .httpStatus(HttpStatus.OK)
                            .build();
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    ApiDataResponse<Product> response = ApiDataResponse.<Product>builder()
                            .success(false)
                            .message("Không tìm thấy sản phẩm có ID: " + id)
                            .data(null)
                            .httpStatus(HttpStatus.NOT_FOUND)
                            .build();
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }

    // 6. DELETE /products/{id} : Xóa sản phẩm
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiDataResponse<Void>> deleteProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            ApiDataResponse<Void> response = ApiDataResponse.<Void>builder()
                    .success(false)
                    .message("Không thể xóa. Không tìm thấy sản phẩm có ID: " + id)
                    .data(null)
                    .httpStatus(HttpStatus.NOT_FOUND)
                    .build();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        productRepository.deleteById(id);

        ApiDataResponse<Void> response = ApiDataResponse.<Void>builder()
                .success(true)
                .message("Xóa sản phẩm thành công")
                .data(null)
                .httpStatus(HttpStatus.NO_CONTENT)
                .build();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
    }
}

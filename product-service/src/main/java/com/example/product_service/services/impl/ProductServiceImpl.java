package com.example.product_service.services.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.product_service.clients.OrderDetailClient;
import com.example.product_service.clients.UserClient;
import com.example.product_service.commons.UserResponse;
import com.example.product_service.dtos.request.ProductRequest;
import com.example.product_service.dtos.response.ApiResponse;
import com.example.product_service.dtos.response.ProductResponse;
import com.example.product_service.dtos.response.TopProductStatResponse;
import com.example.product_service.dtos.response.TopSellingProductResponse;
import com.example.product_service.exceptions.BadRequestException;
import com.example.product_service.mappers.ProductMapper;
import com.example.product_service.models.Product;
import com.example.product_service.services.ProductService;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j(topic = "PRODUCT_SERVICE")
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    
    private final ProductMapper productMapper;
    private final UserClient userClient;
    private final OrderDetailClient orderDetailClient;

    @Override
    @Transactional
    public int insertProduct(ProductRequest request) {
        log.info("Inserting product: {}", request);
        
        Product req = Product.builder()
                .nameProduct(request.getNameProduct())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .categoryId(request.getCategoryId())
                .build();
        return productMapper.insertProduct(req);
    }

    @Override
    public ProductResponse getProductById(Integer id) {
        log.info("Getting product by ID: {}", id);

        ProductResponse product = productMapper.getProductById(id);

        return product;
    }

    @Override
    public ProductResponse upDateProduct(Integer id, ProductRequest request) {
        log.info("Updating product: {}", request);

        Product upDateProduct = Product.builder()
                .id(id)
                .nameProduct(request.getNameProduct())
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .categoryId(request.getCategoryId())
                .build();
        
        productMapper.upDateProduct(upDateProduct);
        return productMapper.getProductById(id);
    
    }

    @Override
    public int deleteProduct(Integer id, Integer userId) {
        log.info("Deleting product by ID={} requested by userId={}", id, userId);

        ApiResponse<String> role = userClient.checkRole(userId);
        String roleName = role.getData();

        if (roleName == null) {
            log.error("User with ID {} not found or role not available", userId);
            throw new BadRequestException("User not found or invalid role");
        }

        if (!"ADMIN".equalsIgnoreCase(roleName)) {
            log.error("User with ID {} is not admin, actual role={}", userId, roleName);
            throw new BadRequestException("User is not admin");
        }

        int deletedCount = productMapper.deleteProduct(id);

        if (deletedCount == 0) {
            log.warn("No product found with ID={} to delete", id);
            throw new BadRequestException("Product not found with id=" + id);
        }

        log.info("Product with ID={} deleted successfully by userId={}", id, userId);
        return deletedCount;
    }

    @Override
    @Transactional
    public void decreaseStockProduct(Integer productId, Integer quantity) {
        ProductResponse product = productMapper.getProductById(productId);
        int currentStock = product.getStockQuantity();

        if (currentStock < quantity) {
            throw new IllegalArgumentException("Not enough stock for product " + productId);
        }

        productMapper.decreaseStock(productId, quantity);
    }

    @Override
    public void increaseStockProduct(Integer productId, Integer quantity) {

        productMapper.increaseStock(productId, quantity);
    }

    @Override
    public List<TopSellingProductResponse> getTopSellingProducts() {
        // 1. Gọi sang order-detail-service để lấy thống kê top sản phẩm
        ApiResponse<List<TopProductStatResponse>> response = orderDetailClient.getTopProduct();
    
        List<TopProductStatResponse> stats = response.getData();
        
        // 2. Join thêm thông tin từ bảng product
        List<TopSellingProductResponse> result = new ArrayList<>();
        for(TopProductStatResponse stat : stats){
            ProductResponse product = productMapper.getProductById(stat.getProductId());
            if(product != null){
                TopSellingProductResponse item = TopSellingProductResponse.builder()
                    .productId(product.getId())
                    .nameProduct(product.getNameProduct())
                    .categoryId(product.getCategoryId())
                    .price(product.getPrice())
                    .totalSold(stat.getTotalSold())
                .build();
                result.add(item);
            }
        }
        return result;
        
    }

    
    


}

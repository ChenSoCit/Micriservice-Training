package com.example.product_service.dtos.request;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;
@Data
@Builder
public class ProductRequest {

    private String nameProduct;

    private String description;

    private BigDecimal price;

    private Integer stockQuantity;

    private Integer categoryId;

}

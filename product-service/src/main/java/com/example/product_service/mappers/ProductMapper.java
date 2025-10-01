package com.example.product_service.mappers;


import com.example.product_service.dtos.response.ProductResponse;
import com.example.product_service.models.Product;

import feign.Param;

public interface ProductMapper {
    
    int insertProduct(Product row);

    ProductResponse getProductById(Integer id);

    int upDateProduct(Product row);

    int deleteProduct(Integer id);

    int insertSelective(Product row);

    int decreaseStock(@Param("productId") Integer productId, @Param("qty") int qty);

    int increaseStock(@Param("productId") Integer productId, @Param("qty") int qty);
}
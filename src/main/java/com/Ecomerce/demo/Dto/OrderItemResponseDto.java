package com.Ecomerce.demo.Dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemResponseDto {
    private Long productId;
    private String productName;
    private int quantity;
    private double price;
    private String productImageUrl;
}
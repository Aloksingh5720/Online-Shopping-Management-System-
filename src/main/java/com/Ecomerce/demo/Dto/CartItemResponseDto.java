package com.Ecomerce.demo.Dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItemResponseDto {
    private Long productId;
    private String productName;
    private double price;
    private int quantity;
    private String imageUrl;
}
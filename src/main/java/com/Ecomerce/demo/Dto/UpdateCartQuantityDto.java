package com.Ecomerce.demo.Dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateCartQuantityDto {
    private Long productId;
    private int quantity;
}
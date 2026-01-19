package com.Ecomerce.demo.Dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class ProductResponseDto {
    private Long id;
    private String name;
    private String description;
    private double price;
    private String category;
    private int stock;
    private boolean active;
    private List<ProductImageResponseDto> images;
    private String primaryImageUrl;
}
package com.Ecomerce.demo.Dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderAnalyticsDto {
    private Long totalOrders;
    private Double totalRevenue;
    private Double averageOrderValue;
    private Long pendingOrders;
    private Long completedOrders;
    private Long cancelledOrders;
}
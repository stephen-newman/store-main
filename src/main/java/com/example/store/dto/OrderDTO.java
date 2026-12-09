package com.example.store.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderDTO {
    private Long id;
    private String description;
    private OrderCustomerDTO customer;
    private List<ProductOrderDTO> products;

    public OrderDTO(Long id, String description, List<ProductOrderDTO> products) {
        this.id = id;
        this.description = description;
        this.products = products;
    }
}

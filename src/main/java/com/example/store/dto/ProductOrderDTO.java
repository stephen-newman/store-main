package com.example.store.dto;

import lombok.Data;

@Data
public class ProductOrderDTO {
    private Long id;
    private String description;

    public ProductOrderDTO(Long id, String description) {
        this.id = id;
        this.description = description;
    }
}

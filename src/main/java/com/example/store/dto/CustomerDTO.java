package com.example.store.dto;

import lombok.Data;

import java.util.List;

@Data
public class CustomerDTO {
    private Long id;
    private String name;
    private List<CustomerOrderDTO> orders;

    public CustomerDTO(Long id, String name) {
        this.id = id;
        this.name = name;
    }
}

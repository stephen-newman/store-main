package com.example.store.repository;

import com.example.store.dto.CustomerDTO;
import com.example.store.entity.Customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("SELECT new com.example.store.dto.CustomerDTO(c.id, c.name) FROM Customer c")
    @NonNull Page<CustomerDTO> findCustomers(@NonNull Pageable pageable);

    @Query("SELECT new com.example.store.dto.CustomerDTO(c.id, c.name) FROM Customer c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', ?1, '%'))")
    @NonNull Page<CustomerDTO> searchCustomers(@NonNull String name, @NonNull Pageable pageable);
}

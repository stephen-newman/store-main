package com.example.store.repository;

import com.example.store.dto.OrderDTO;
import com.example.store.entity.Order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT new com.example.store.dto.OrderDTO(o.id, o.description, " +
           "(SELECT new com.example.store.dto.ProductOrderDTO(p.id, p.description) " +
           "FROM Order o2 JOIN o2.products p WHERE o2 = o)) " +
           "FROM Order o")
    @NonNull Page<OrderDTO> findOrders(@NonNull Pageable pageable);
}

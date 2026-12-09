package com.example.store.repository;

import com.example.store.dto.ProductDTO;
import com.example.store.entity.Product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT new com.example.store.dto.ProductDTO(p.id, p.description, " +
           "(SELECT o.id FROM Order o JOIN o.products p2 WHERE p2 = p)) " +
           "FROM Product p")
    @NonNull Page<ProductDTO> findProducts(@NonNull Pageable pageable);

    @Query("SELECT new com.example.store.dto.ProductDTO(p.id, p.description, " +
           "(SELECT o.id FROM Order o JOIN o.products p2 WHERE p2 = p)) " +
           "FROM Product p WHERE p.id = ?1")
    @NonNull ProductDTO findProductById(@NonNull Long id);
}

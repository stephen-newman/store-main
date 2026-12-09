package com.example.store.repository;

import com.example.store.entity.Product;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = {"orders"})
    @NonNull Page<Product> findAll(@NonNull Pageable pageable);

    @EntityGraph(attributePaths = {"orders"})
    @NonNull Optional<Product> findProductById(@NonNull Long id);
}

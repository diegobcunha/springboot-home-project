package com.diegocunha.javaproject.spring.project.demo.product.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.diegocunha.javaproject.spring.project.demo.product.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>{
    Optional<Product> findBySku(String sku);
    Optional<Product> findByName(String name);
}

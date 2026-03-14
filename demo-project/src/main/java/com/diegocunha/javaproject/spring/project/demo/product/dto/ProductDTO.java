package com.diegocunha.javaproject.spring.project.demo.product.dto;

import java.math.BigDecimal;

public record ProductDTO(
        Long id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        Integer quantity,
        Boolean active
) {}

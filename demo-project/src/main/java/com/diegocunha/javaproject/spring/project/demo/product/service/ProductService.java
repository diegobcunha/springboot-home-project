package com.diegocunha.javaproject.spring.project.demo.product.service;

import com.diegocunha.javaproject.spring.project.demo.product.dto.ProductDTO;
import java.util.List;

public interface ProductService {
    List<ProductDTO> findAll();
    ProductDTO findById(Long id);
    ProductDTO create(ProductDTO product);
    ProductDTO update(Long id, ProductDTO product);
    void delete(Long id);
}

package com.diegocunha.javaproject.spring.project.demo.product.service;

import com.diegocunha.javaproject.spring.project.demo.product.dto.ProductDTO;
import com.diegocunha.javaproject.spring.project.demo.product.entity.Product;
import com.diegocunha.javaproject.spring.project.demo.product.exception.ResourceNotFoundException;
import com.diegocunha.javaproject.spring.project.demo.product.repository.ProductRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> findAll() {
        return repository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO findById(Long id) {
        return repository.findById(id).map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    }

    @Override
    @Transactional
    public ProductDTO create(ProductDTO productDto) {
        if (productDto.getSku() == null || productDto.getSku().isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }
        repository.findBySku(productDto.getSku()).ifPresent(ex -> {
            throw new IllegalArgumentException("SKU already exists: " + productDto.getSku());
        });
        Product product = toEntity(productDto);
        product.setId(null);
        Product saved = repository.save(product);
        return toDto(saved);
    }

    @Override
    @Transactional
    public ProductDTO update(Long id, ProductDTO productDto) {
        Product existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));

        if (productDto.getSku() != null && !productDto.getSku().isBlank() && !productDto.getSku().equals(existing.getSku())) {
            repository.findBySku(productDto.getSku()).ifPresent(other -> {
                throw new IllegalArgumentException("SKU already exists: " + productDto.getSku());
            });
            existing.setSku(productDto.getSku());
        }

        if (productDto.getName() != null) existing.setName(productDto.getName());
        if (productDto.getDescription() != null) existing.setDescription(productDto.getDescription());
        if (productDto.getPrice() != null) existing.setPrice(productDto.getPrice());
        if (productDto.getQuantity() != null) existing.setQuantity(productDto.getQuantity());
        if (productDto.getActive() != null) existing.setActive(productDto.getActive());

        Product updated = repository.save(existing);
        return toDto(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
        repository.delete(existing);
    }

    private ProductDTO toDto(Product entity) {
        return ProductDTO.builder()
                .id(entity.getId())
                .sku(entity.getSku())
                .name(entity.getName())
                .description(entity.getDescription())
                .price(entity.getPrice())
                .quantity(entity.getQuantity())
                .active(entity.getActive())
                .build();
    }

    private Product toEntity(ProductDTO dto) {
        return Product.builder()
                .id(dto.getId())
                .sku(dto.getSku())
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .active(dto.getActive() == null ? true : dto.getActive())
                .build();
    }
}

package com.diegocunha.javaproject.spring.project.demo.product.service;

import com.diegocunha.javaproject.spring.project.demo.product.dto.ProductDTO;
import com.diegocunha.javaproject.spring.project.demo.product.entity.Product;
import com.diegocunha.javaproject.spring.project.demo.product.exception.ResourceNotFoundException;
import com.diegocunha.javaproject.spring.project.demo.product.repository.ProductRepository;
import java.util.List;
import java.util.Objects;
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
        return repository.findAll().stream().map(this::toDto).toList();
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
        if (productDto.sku() == null || productDto.sku().isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }
        repository.findBySku(productDto.sku()).ifPresent(ex -> {
            throw new IllegalArgumentException("SKU already exists: " + productDto.sku());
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

        if (productDto.sku() != null && !productDto.sku().isBlank() && !productDto.sku().equals(existing.getSku())) {
            repository.findBySku(productDto.sku()).ifPresent(other -> {
                throw new IllegalArgumentException("SKU already exists: " + productDto.sku());
            });
            existing.setSku(productDto.sku());
        }

        if (productDto.name() != null) existing.setName(productDto.name());
        if (productDto.description() != null) existing.setDescription(productDto.description());
        if (productDto.price() != null) existing.setPrice(productDto.price());
        if (productDto.quantity() != null) existing.setQuantity(productDto.quantity());
        if (productDto.active() != null) existing.setActive(productDto.active());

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
        return new ProductDTO(
                entity.getId(),
                entity.getSku(),
                entity.getName(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getQuantity(),
                entity.getActive()
        );
    }

    private Product toEntity(ProductDTO dto) {
        return Product.builder()
                .id(dto.id())
                .sku(dto.sku())
                .name(dto.name())
                .description(dto.description())
                .price(dto.price())
                .quantity(dto.quantity())
                .active(Objects.requireNonNullElse(dto.active(), true))
                .build();
    }
}

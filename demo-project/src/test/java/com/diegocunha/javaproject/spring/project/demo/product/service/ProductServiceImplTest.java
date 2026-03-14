package com.diegocunha.javaproject.spring.project.demo.product.service;

import com.diegocunha.javaproject.spring.project.demo.product.dto.ProductDTO;
import com.diegocunha.javaproject.spring.project.demo.product.entity.Product;
import com.diegocunha.javaproject.spring.project.demo.product.exception.ResourceNotFoundException;
import com.diegocunha.javaproject.spring.project.demo.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductServiceImpl service;

    private Product product;
    private ProductDTO productDTO;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1L)
                .sku("SKU-001")
                .name("Test Product")
                .description("Description")
                .price(BigDecimal.valueOf(100.0))
                .quantity(10)
                .active(true)
                .build();

        productDTO = new ProductDTO(1L, "SKU-001", "Test Product", "Description", BigDecimal.valueOf(100.0), 10, true);
    }

    @Test
    void findAll_ShouldReturnListOfProductDTOs() {
        when(repository.findAll()).thenReturn(List.of(product));

        List<ProductDTO> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals(productDTO.name(), result.get(0).name());
        verify(repository, times(1)).findAll();
    }

    @Test
    void findById_ShouldReturnProductDTO_WhenExists() {
        when(repository.findById(1L)).thenReturn(Optional.of(product));

        ProductDTO result = service.findById(1L);

        assertEquals(productDTO.id(), result.id());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void findById_ShouldThrowException_WhenNotExists() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(1L));
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void create_ShouldReturnCreatedProductDTO() {
        ProductDTO input = new ProductDTO(null, "SKU-002", "New Product", null, BigDecimal.valueOf(50.0), 5, null);

        Product savedProduct = Product.builder()
                .id(2L)
                .sku("SKU-002")
                .name("New Product")
                .price(BigDecimal.valueOf(50.0))
                .quantity(5)
                .active(true)
                .build();

        when(repository.findBySku("SKU-002")).thenReturn(Optional.empty());
        when(repository.save(any(Product.class))).thenReturn(savedProduct);

        ProductDTO result = service.create(input);

        assertEquals(2L, result.id());
        assertEquals("SKU-002", result.sku());
        verify(repository, times(1)).findBySku("SKU-002");
        verify(repository, times(1)).save(any(Product.class));
    }

    @Test
    void create_ShouldThrowException_WhenSkuExists() {
        ProductDTO input = new ProductDTO(null, "SKU-001", null, null, null, null, null);

        when(repository.findBySku("SKU-001")).thenReturn(Optional.of(product));

        assertThrows(IllegalArgumentException.class, () -> service.create(input));
        verify(repository, times(1)).findBySku("SKU-001");
        verify(repository, never()).save(any(Product.class));
    }

    @Test
    void create_ShouldThrowException_WhenSkuIsNull() {
        ProductDTO input = new ProductDTO(null, null, null, null, null, null, null);

        assertThrows(IllegalArgumentException.class, () -> service.create(input));
        verify(repository, never()).findBySku(anyString());
    }

    @Test
    void update_ShouldReturnUpdatedProductDTO() {
        ProductDTO updateInput = new ProductDTO(null, null, "Updated Name", null, BigDecimal.valueOf(150.0), null, null);

        Product updatedProduct = Product.builder()
                .id(1L)
                .sku("SKU-001")
                .name("Updated Name")
                .description("Description")
                .price(BigDecimal.valueOf(150.0))
                .quantity(10)
                .active(true)
                .build();

        when(repository.findById(1L)).thenReturn(Optional.of(product));
        when(repository.save(any(Product.class))).thenReturn(updatedProduct);

        ProductDTO result = service.update(1L, updateInput);

        assertEquals("Updated Name", result.name());
        assertEquals(BigDecimal.valueOf(150.0), result.price());
        verify(repository, times(1)).findById(1L);
        verify(repository, times(1)).save(any(Product.class));
    }

    @Test
    void update_ShouldThrowException_WhenNotExists() {
        ProductDTO updateInput = new ProductDTO(null, null, "New Name", null, null, null, null);

        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.update(1L, updateInput));
        verify(repository, times(1)).findById(1L);
        verify(repository, never()).save(any(Product.class));
    }

    @Test
    void update_ShouldThrowException_WhenSkuAlreadyExists() {
        ProductDTO updateInput = new ProductDTO(null, "SKU-002", null, null, null, null, null);

        when(repository.findById(1L)).thenReturn(Optional.of(product));
        when(repository.findBySku("SKU-002")).thenReturn(Optional.of(new Product()));

        assertThrows(IllegalArgumentException.class, () -> service.update(1L, updateInput));
        verify(repository, times(1)).findBySku("SKU-002");
    }

    @Test
    void delete_ShouldCallRepositoryDelete() {
        when(repository.findById(1L)).thenReturn(Optional.of(product));

        service.delete(1L);

        verify(repository, times(1)).findById(1L);
        verify(repository, times(1)).delete(product);
    }

    @Test
    void delete_ShouldThrowException_WhenNotExists() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.delete(1L));
        verify(repository, times(1)).findById(1L);
        verify(repository, never()).delete(any(Product.class));
    }
}

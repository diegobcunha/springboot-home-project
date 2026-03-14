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
import java.util.Arrays;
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

        productDTO = ProductDTO.builder()
                .id(1L)
                .sku("SKU-001")
                .name("Test Product")
                .description("Description")
                .price(BigDecimal.valueOf(100.0))
                .quantity(10)
                .active(true)
                .build();
    }

    @Test
    void findAll_ShouldReturnListOfProductDTOs() {
        when(repository.findAll()).thenReturn(Arrays.asList(product));

        List<ProductDTO> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals(productDTO.getName(), result.get(0).getName());
        verify(repository, times(1)).findAll();
    }

    @Test
    void findById_ShouldReturnProductDTO_WhenExists() {
        when(repository.findById(1L)).thenReturn(Optional.of(product));

        ProductDTO result = service.findById(1L);

        assertEquals(productDTO.getId(), result.getId());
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
        ProductDTO input = ProductDTO.builder()
                .sku("SKU-002")
                .name("New Product")
                .price(BigDecimal.valueOf(50.0))
                .quantity(5)
                .build();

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

        assertEquals(2L, result.getId());
        assertEquals("SKU-002", result.getSku());
        verify(repository, times(1)).findBySku("SKU-002");
        verify(repository, times(1)).save(any(Product.class));
    }

    @Test
    void create_ShouldThrowException_WhenSkuExists() {
        ProductDTO input = ProductDTO.builder().sku("SKU-001").build();

        when(repository.findBySku("SKU-001")).thenReturn(Optional.of(product));

        assertThrows(IllegalArgumentException.class, () -> service.create(input));
        verify(repository, times(1)).findBySku("SKU-001");
        verify(repository, never()).save(any(Product.class));
    }

    @Test
    void create_ShouldThrowException_WhenSkuIsNull() {
        ProductDTO input = ProductDTO.builder().sku(null).build();

        assertThrows(IllegalArgumentException.class, () -> service.create(input));
        verify(repository, never()).findBySku(anyString());
    }

    @Test
    void update_ShouldReturnUpdatedProductDTO() {
        ProductDTO updateInput = ProductDTO.builder()
                .name("Updated Name")
                .price(BigDecimal.valueOf(150.0))
                .build();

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

        assertEquals("Updated Name", result.getName());
        assertEquals(BigDecimal.valueOf(150.0), result.getPrice());
        verify(repository, times(1)).findById(1L);
        verify(repository, times(1)).save(any(Product.class));
    }

    @Test
    void update_ShouldThrowException_WhenNotExists() {
        ProductDTO updateInput = ProductDTO.builder().name("New Name").build();

        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.update(1L, updateInput));
        verify(repository, times(1)).findById(1L);
        verify(repository, never()).save(any(Product.class));
    }

    @Test
    void update_ShouldThrowException_WhenSkuAlreadyExists() {
        ProductDTO updateInput = ProductDTO.builder().sku("SKU-002").build();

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

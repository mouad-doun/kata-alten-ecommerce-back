package fr.alten.producttrial.service;

import fr.alten.producttrial.dto.ProductDTO;
import fr.alten.producttrial.model.Product;
import fr.alten.producttrial.repository.ProductRepository;
import fr.alten.producttrial.service.impl.ProductServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product product1;
    private Product product2;
    private ProductDTO product1DTO;
    private ProductDTO product2DTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        product1 = new Product();
        product1.setId(1L);
        product1.setName("Product 1");
        product1.setPrice(100.0);

        product1DTO = new ProductDTO();
        product1DTO.setId(1L);
        product1DTO.setName("Product 1");
        product1DTO.setPrice(100.0);

        product2 = new Product();
        product2.setId(2L);
        product2.setName("Product 2");
        product2.setPrice(200.0);

        product2DTO = new ProductDTO();
        product2DTO.setId(2L);
        product2DTO.setName("Product 2");
        product2DTO.setPrice(200.0);
    }

    @Test
    void testGetAllProducts() {
        when(productRepository.findAll()).thenReturn(Arrays.asList(product1, product2));

        List<ProductDTO> products = productService.getAllProducts();

        assertEquals(2, products.size());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void testGetProductByIdFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));

        Optional<ProductDTO> result = productService.getProductById(1L);

        assertTrue(result.isPresent());
        assertEquals("Product 1", result.get().getName());
    }

    @Test
    void testGetProductByIdNotFound() {
        when(productRepository.findById(3L)).thenReturn(Optional.empty());

        Optional<ProductDTO> result = productService.getProductById(3L);

        assertFalse(result.isPresent());
    }

    @Test
    void testCreateProduct() {
        when(productRepository.save(ArgumentMatchers.any(Product.class))).thenReturn(product1);

        ProductDTO created = productService.createProduct(product1DTO);

        assertNotNull(created);
        assertEquals("Product 1", created.getName());
        verify(productRepository, times(1)).save(product1);
    }

    @Test
    void testUpdateProductFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(productRepository.save(ArgumentMatchers.any(Product.class))).thenReturn(product1);

        Optional<ProductDTO> updated = productService.updateProduct(1L, product1DTO);

        assertTrue(updated.isPresent());
        assertEquals("Product 1", updated.get().getName());
        verify(productRepository, times(1)).save(product1);
    }

    @Test
    void testUpdateProductNotFound() {
        when(productRepository.findById(3L)).thenReturn(Optional.empty());

        Optional<ProductDTO> updated = productService.updateProduct(3L, product1DTO);

        assertFalse(updated.isPresent());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testDeleteProductFound() {
        when(productRepository.existsById(1L)).thenReturn(true);
        doNothing().when(productRepository).deleteById(1L);

        boolean deleted = productService.deleteProduct(1L);

        assertTrue(deleted);
        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteProductNotFound() {
        when(productRepository.existsById(3L)).thenReturn(false);

        boolean deleted = productService.deleteProduct(3L);

        assertFalse(deleted);
        verify(productRepository, never()).deleteById(anyLong());
    }
}

package fr.alten.producttrial.controller;

import fr.alten.producttrial.dto.ProductDTO;
import fr.alten.producttrial.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    private ProductDTO product1;
    private ProductDTO product2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        product1 = new ProductDTO();
        product1.setId(1L);
        product1.setName("Product 1");

        product2 = new ProductDTO();
        product2.setId(2L);
        product2.setName("Product 2");
    }

    private void mockAdminUser(String email) {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(email);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void testGetAllProducts() {
        when(productService.getAllProducts()).thenReturn(Arrays.asList(product1, product2));

        ResponseEntity<List<ProductDTO>> response = productController.getAllProducts();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        verify(productService, times(1)).getAllProducts();
    }

    @Test
    void testGetProductByIdFound() {
        when(productService.getProductById(1L)).thenReturn(Optional.of(product1));

        ResponseEntity<ProductDTO> response = productController.getProductById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(product1, response.getBody());
    }

    @Test
    void testGetProductByIdNotFound() {
        when(productService.getProductById(3L)).thenReturn(Optional.empty());

        ResponseEntity<ProductDTO> response = productController.getProductById(3L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testCreateProductAsAdmin() {
        mockAdminUser("admin@admin.com");

        ProductDTO toCreate = new ProductDTO();
        toCreate.setName("New Product");

        when(productService.createProduct(any(ProductDTO.class))).thenReturn(product1);

        ResponseEntity<ProductDTO> response = productController.createProduct(toCreate);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(product1, response.getBody());
        verify(productService, times(1)).createProduct(any(ProductDTO.class));
    }

    @Test
    void testCreateProductAsNonAdmin() {
        mockAdminUser("user@example.com");

        ProductDTO toCreate = new ProductDTO();
        toCreate.setName("New Product");

        ResponseEntity<ProductDTO> response = productController.createProduct(toCreate);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(productService, never()).createProduct(any());
    }

    @Test
    void testUpdateProductAsAdmin() {
        mockAdminUser("admin@admin.com");

        when(productService.updateProduct(eq(1L), any(ProductDTO.class))).thenReturn(Optional.of(product1));

        ResponseEntity<ProductDTO> response = productController.updateProduct(1L, product1);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(product1, response.getBody());
    }

    @Test
    void testUpdateProductAsNonAdmin() {
        mockAdminUser("user@example.com");

        ResponseEntity<ProductDTO> response = productController.updateProduct(1L, product1);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(productService, never()).updateProduct(anyLong(), any());
    }

    @Test
    void testDeleteProductAsAdmin() {
        mockAdminUser("admin@admin.com");
        when(productService.deleteProduct(1L)).thenReturn(true);

        ResponseEntity<Void> response = productController.deleteProduct(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(productService, times(1)).deleteProduct(1L);
    }

    @Test
    void testDeleteProductAsNonAdmin() {
        mockAdminUser("user@example.com");

        ResponseEntity<Void> response = productController.deleteProduct(1L);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(productService, never()).deleteProduct(anyLong());
    }
}

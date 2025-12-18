package fr.alten.producttrial.integration;

import fr.alten.producttrial.dto.AuthRequest;
import fr.alten.producttrial.dto.AuthResponse;
import fr.alten.producttrial.dto.ProductDTO;
import fr.alten.producttrial.dto.UserDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class IntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    @Test
    void testFullFlow_AdminAndUser() {
        //Create admin account
        UserDTO adminUser = new UserDTO();
        adminUser.setEmail("admin@admin.com");
        adminUser.setUsername("admin");
        adminUser.setFirstname("Admin");
        adminUser.setPassword("adminpass");

        ResponseEntity<UserDTO> createAdminResp = restTemplate.postForEntity(
                baseUrl() + "/api/account", adminUser, UserDTO.class);
        assertEquals(HttpStatus.CREATED, createAdminResp.getStatusCode());

        //Login admin to get JWT
        AuthRequest adminLogin = new AuthRequest();
        adminLogin.setEmail("admin@admin.com");
        adminLogin.setPassword("adminpass");

        ResponseEntity<AuthResponse> loginResp = restTemplate.postForEntity(
                baseUrl() + "/api/token", adminLogin, AuthResponse.class);
        assertEquals(HttpStatus.OK, loginResp.getStatusCode());
        String adminToken = loginResp.getBody().getToken();
        assertNotNull(adminToken);

        HttpHeaders adminHeaders = new HttpHeaders();
        adminHeaders.setBearerAuth(adminToken);

        //Admin creates a product
        ProductDTO product = new ProductDTO();
        product.setName("Test Product");
        product.setPrice(50.0);
        product.setCode("TT000");

        HttpEntity<ProductDTO> createProductReq = new HttpEntity<>(product, adminHeaders);
        ResponseEntity<ProductDTO> productResp = restTemplate.exchange(
                baseUrl() + "/api/products", HttpMethod.POST, createProductReq, ProductDTO.class);

        assertEquals(HttpStatus.CREATED, productResp.getStatusCode());
        assertNotNull(productResp.getBody());
        Long productId = productResp.getBody().getId();

        //Admin updates the product
        product.setName("Updated Product");
        HttpEntity<ProductDTO> updateReq = new HttpEntity<>(product, adminHeaders);
        ResponseEntity<ProductDTO> updateResp = restTemplate.exchange(
                baseUrl() + "/api/products/" + productId, HttpMethod.PATCH, updateReq, ProductDTO.class);
        assertEquals(HttpStatus.OK, updateResp.getStatusCode());
        assertEquals("Updated Product", updateResp.getBody().getName());

        //Admin deletes the product
        HttpEntity<Void> deleteReq = new HttpEntity<>(adminHeaders);
        ResponseEntity<Void> deleteResp = restTemplate.exchange(
                baseUrl() + "/api/products/" + productId, HttpMethod.DELETE, deleteReq, Void.class);
        assertEquals(HttpStatus.NO_CONTENT, deleteResp.getStatusCode());

        //Create regular user
        UserDTO regularUser = new UserDTO();
        regularUser.setEmail("user@example.com");
        regularUser.setUsername("user");
        regularUser.setFirstname("User");
        regularUser.setPassword("userpass");

        ResponseEntity<UserDTO> createUserResp = restTemplate.postForEntity(
                baseUrl() + "/api/account", regularUser, UserDTO.class);
        assertEquals(HttpStatus.CREATED, createUserResp.getStatusCode());

        //Login user
        AuthRequest userLogin = new AuthRequest();
        userLogin.setEmail("user@example.com");
        userLogin.setPassword("userpass");

        ResponseEntity<AuthResponse> userLoginResp = restTemplate.postForEntity(
                baseUrl() + "/api/token", userLogin, AuthResponse.class);
        assertEquals(HttpStatus.OK, userLoginResp.getStatusCode());
        String userToken = userLoginResp.getBody().getToken();

        HttpHeaders userHeaders = new HttpHeaders();
        userHeaders.setBearerAuth(userToken);

        //Regular user tries to create a product → should fail with 403
        ProductDTO forbiddenProduct = new ProductDTO();
        forbiddenProduct.setName("Forbidden Product");
        forbiddenProduct.setPrice(10.0);

        HttpEntity<ProductDTO> forbiddenReq = new HttpEntity<>(forbiddenProduct, userHeaders);
        ResponseEntity<ProductDTO> forbiddenResp = restTemplate.exchange(
                baseUrl() + "/api/products", HttpMethod.POST, forbiddenReq, ProductDTO.class);
        assertEquals(HttpStatus.FORBIDDEN, forbiddenResp.getStatusCode());
    }
}

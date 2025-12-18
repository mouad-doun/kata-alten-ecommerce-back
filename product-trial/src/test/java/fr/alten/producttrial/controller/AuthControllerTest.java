package fr.alten.producttrial.controller;

import fr.alten.producttrial.dto.AuthRequest;
import fr.alten.producttrial.dto.AuthResponse;
import fr.alten.producttrial.dto.UserDTO;
import fr.alten.producttrial.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthController authController;

    private UserDTO userDTO;
    private AuthRequest authRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        userDTO = new UserDTO();
        userDTO.setEmail("test@example.com");
        userDTO.setUsername("testuser");
        userDTO.setFirstname("Test");
        userDTO.setPassword("password123");

        authRequest = new AuthRequest();
        authRequest.setEmail("test@example.com");
        authRequest.setPassword("password123");
    }

    @Test
    void testCreateAccount() {
        when(userService.createUser(userDTO)).thenReturn(userDTO);

        ResponseEntity<UserDTO> response = authController.createAccount(userDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(userDTO, response.getBody());
        verify(userService, times(1)).createUser(userDTO);
    }

    @Test
    void testLogin() {
        String mockToken = "mock-jwt-token";
        when(userService.authenticate(authRequest.getEmail(), authRequest.getPassword())).thenReturn(mockToken);

        ResponseEntity<AuthResponse> response = authController.login(authRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(mockToken, response.getBody().getToken());
        verify(userService, times(1)).authenticate(authRequest.getEmail(), authRequest.getPassword());
    }

    @Test
    void testLoginInvalidCredentials() {
        when(userService.authenticate(authRequest.getEmail(), authRequest.getPassword()))
                .thenThrow(new RuntimeException("Invalid credentials"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> authController.login(authRequest));

        assertEquals("Invalid credentials", exception.getMessage());
        verify(userService, times(1)).authenticate(authRequest.getEmail(), authRequest.getPassword());
    }
}

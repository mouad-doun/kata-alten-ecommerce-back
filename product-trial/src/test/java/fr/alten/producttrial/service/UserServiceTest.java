package fr.alten.producttrial.service;

import fr.alten.producttrial.dto.UserDTO;
import fr.alten.producttrial.model.User;
import fr.alten.producttrial.repository.UserRepository;
import fr.alten.producttrial.service.impl.UserServiceImpl;
import fr.alten.producttrial.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserServiceImpl userService;

    private UserDTO userDTO;
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        userDTO = new UserDTO();
        userDTO.setEmail("test@example.com");
        userDTO.setUsername("testuser");
        userDTO.setFirstname("Test");
        userDTO.setPassword("password123");
    }

    @Test
    void testCreateUser() {
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDTO created = userService.createUser(userDTO);

        assertNotNull(created);
        assertEquals("test@example.com", created.getEmail());
        assertEquals("testuser", created.getUsername());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertTrue(passwordEncoder.matches("password123", savedUser.getPassword()));
    }

    @Test
    void testAuthenticateSuccess() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword(passwordEncoder.encode("password123"));

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken("test@example.com")).thenReturn("mock-jwt-token");

        String token = userService.authenticate("test@example.com", "password123");

        assertEquals("mock-jwt-token", token);
    }

    @Test
    void testAuthenticateInvalidEmail() {
        when(userRepository.findByEmail("wrong@example.com")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.authenticate("wrong@example.com", "password123");
        });

        assertEquals("Invalid credentials", exception.getMessage());
    }

    @Test
    void testAuthenticateInvalidPassword() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword(passwordEncoder.encode("password123"));

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.authenticate("test@example.com", "wrongpassword");
        });

        assertEquals("Invalid credentials", exception.getMessage());
    }
}

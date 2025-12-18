package fr.alten.producttrial.service;

import fr.alten.producttrial.dto.UserDTO;

public interface UserService {
    UserDTO createUser(UserDTO userDTO);
    String authenticate(String email, String password);
}

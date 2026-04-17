package se.gritacademy.antonsworkshop.service;

import se.gritacademy.antonsworkshop.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    // Publik registrering
    User registerUser(User user);

    // ADMIN CRUD
    User createUser(User user);
    User findUser(Long id);
    User updateUser(Long id, User updated);
    void deleteUser(Long id);

    // Lists
    List<User> findAllUsers();

    // Lookups
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);

    // Checks
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    // Enable/Disable
    void enable(Long id);
    void disable(Long id);
}
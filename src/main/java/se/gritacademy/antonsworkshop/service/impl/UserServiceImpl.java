package se.gritacademy.antonsworkshop.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import se.gritacademy.antonsworkshop.model.User;
import se.gritacademy.antonsworkshop.repository.UserRepository;
import se.gritacademy.antonsworkshop.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public User registerUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())){
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(user.getEmail())){
            throw new RuntimeException("Email already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setEnabled(true);
        user.setRole(User.Role.USER);

        // Spara användaren
        User saved = userRepository.save(user);


        System.out.println("REGISTERED USER ID = " + saved.getId());

        return saved;
    }

        @Override
        public User createUser(User user) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setCreatedAt(LocalDateTime.now());
            user.setEnabled(true);


            if (user.getRole() == null) {
                user.setRole(User.Role.USER);
            }
            return userRepository.save(user);
        }

        @Override
        public User findUser(Long id) {
            return userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

        @Override
        public List<User> findAllUsers() {
            return userRepository.findAll();
        }

        @Override
        public User updateUser(Long id, User updated) {
            User user = findUser(id);

            user.setEmail(updated.getEmail());
            user.setUsername(updated.getUsername());


            return userRepository.save(user);
        }

        @Override
        public void deleteUser(Long id) {
            if (!userRepository.existsById(id)) {
                throw new RuntimeException("User not found");
            }
            userRepository.deleteById(id);
        }

        @Override
        public Optional<User> findByUsername(String username) {
            return userRepository.findByUsername(username);
        }

        @Override
        public Optional<User> findByEmail(String email) {
            return userRepository.findByEmail(email);
        }

        @Override
        public boolean existsByUsername(String username) {
            return userRepository.existsByUsername(username);
        }

        @Override
        public boolean existsByEmail(String email) {
            return userRepository.existsByEmail(email);
        }

        @Override
        public void enable(Long id) {
            User user = findUser(id);
            user.setEnabled(true);
            userRepository.save(user);
        }

        @Override
        public void disable(Long id) {
            User user = findUser(id);
            user.setEnabled(false);
            userRepository.save(user);
        }
    }

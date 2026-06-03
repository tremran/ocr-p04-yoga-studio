package com.openclassrooms.starterjwt.services;

import com.openclassrooms.starterjwt.exception.NotFoundException;
import com.openclassrooms.starterjwt.models.User;
import com.openclassrooms.starterjwt.repository.UserRepository;

import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void delete(Long id) {
        this.userRepository.deleteById(id);
    }

    public User findById(Long id) {
        User user = this.userRepository.findById(id).orElse(null);
        if (user == null) {
            throw new NotFoundException("User not found with id: " + id);
        }
        return user;
    }

    public User findByEmail(String email) {
        User user = this.userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            throw new NotFoundException("User not found with email: " + email);
        }
        return user;
    }

    public boolean emailExists(String email) {
        return this.userRepository.existsByEmail(email);
    }

    public User save(String email, String lastName, String firstName, String password) {
        User user = new User(email, lastName, firstName, password, false);
        return this.userRepository.save(user);
    }
}

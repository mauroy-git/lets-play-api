package com.letsplay.service;

import com.letsplay.dto.UserResponse;
import com.letsplay.exception.ResourceNotFoundException;
import com.letsplay.model.User;
import com.letsplay.repository.ProductRepository;
import com.letsplay.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    public UserResponse getUserById(String id) {
        User user = findUserOrThrow(id);
        return UserResponse.fromEntity(user);
    }

    public void deleteUser(String id) {
        User user = findUserOrThrow(id);
        // Clean up the user's products so we don't leave orphaned records behind.
        productRepository.deleteAll(productRepository.findByUserId(user.getId()));
        userRepository.delete(user);
    }

    private User findUserOrThrow(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}

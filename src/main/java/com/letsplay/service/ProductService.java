package com.letsplay.service;

import com.letsplay.dto.ProductRequest;
import com.letsplay.dto.ProductResponse;
import com.letsplay.exception.ForbiddenException;
import com.letsplay.exception.ResourceNotFoundException;
import com.letsplay.model.Product;
import com.letsplay.model.Role;
import com.letsplay.model.User;
import com.letsplay.repository.ProductRepository;
import com.letsplay.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    public ProductResponse getProductById(String id) {
        return ProductResponse.fromEntity(findProductOrThrow(id));
    }

    public ProductResponse createProduct(ProductRequest request, String requesterEmail) {
        User owner = findUserByEmail(requesterEmail);

        Product product = Product.builder()
                .name(request.getName().trim())
                .description(request.getDescription())
                .price(request.getPrice())
                .userId(owner.getId())
                .build();

        return ProductResponse.fromEntity(productRepository.save(product));
    }

    public ProductResponse updateProduct(String id, ProductRequest request, String requesterEmail) {
        Product product = findProductOrThrow(id);
        User requester = findUserByEmail(requesterEmail);
        assertOwnerOrAdmin(product, requester);

        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());

        return ProductResponse.fromEntity(productRepository.save(product));
    }

    public void deleteProduct(String id, String requesterEmail) {
        Product product = findProductOrThrow(id);
        User requester = findUserByEmail(requesterEmail);
        assertOwnerOrAdmin(product, requester);

        productRepository.delete(product);
    }

    private void assertOwnerOrAdmin(Product product, User requester) {
        boolean isOwner = product.getUserId() != null && product.getUserId().equals(requester.getId());
        boolean isAdmin = requester.getRole() == Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("You do not have permission to modify this product");
        }
    }

    private Product findProductOrThrow(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }
}

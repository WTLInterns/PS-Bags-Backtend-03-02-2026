package com.garja.Garja.Controller;

import com.garja.Garja.DTO.response.CartResponse;
import com.garja.Garja.Service.CartService;
import com.garja.Garja.Repo.UserRepo;
import com.garja.Garja.Model.User;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user/cart")
@RequiredArgsConstructor
public class CartController {

    private static final Logger logger = LoggerFactory.getLogger(CartController.class);

    private final CartService cartService;
    private final UserRepo userRepository;

    @PostMapping("/add/{productId}")
    public ResponseEntity<?> addProductToCart(
            @PathVariable Integer productId,
            @RequestParam(defaultValue = "1") int quantity) {
        try {
            Integer userId = getUserIdFromJWT();
            CartResponse response = cartService.addProductToCart(userId, productId, quantity);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            logger.error("Error adding product to cart: " + e.getMessage());
            return ResponseEntity.status(401).body(Map.of(
                "error", "Authentication required",
                "message", "Please login to add items to cart"
            ));
        } catch (Exception e) {
            logger.error("Unexpected error adding to cart: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of(
                "error", "Internal server error",
                "message", "Failed to add item to cart"
            ));
        }
    }

    @GetMapping
    public ResponseEntity<CartResponse> getCart() {
        try {
            Integer userId = getUserIdFromJWT();
            return ResponseEntity.ok(cartService.getCart(userId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<CartResponse> removeProductFromCart(@PathVariable Integer productId) {
        try {
            Integer userId = getUserIdFromJWT();
            return ResponseEntity.ok(cartService.removeProductFromCart(userId, productId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/update/{productId}")
    public ResponseEntity<CartResponse> updateProductQuantity(
            @PathVariable Integer productId,
            @RequestParam int quantity) {
        try {
            Integer userId = getUserIdFromJWT();
            return ResponseEntity.ok(cartService.updateProductQuantity(userId, productId, quantity));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/size/{productId}")
    public ResponseEntity<CartResponse> updateProductSize(
            @PathVariable Integer productId,
            @RequestParam String size) {
        try {
            Integer userId = getUserIdFromJWT();
            return ResponseEntity.ok(cartService.updateProductSize(userId, productId, size));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/clear")
    public ResponseEntity<String> clearCart() {
        try {
            Integer userId = getUserIdFromJWT();
            cartService.clearCart(userId);
            return ResponseEntity.ok("Cart cleared successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Failed to clear cart");
        }
    }

    // Helper method to get userId from JWT token
    private Integer getUserIdFromJWT() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            logger.info("Authentication object: " + (authentication != null ? authentication.getClass().getSimpleName() : "null"));
            logger.info("Is authenticated: " + (authentication != null ? authentication.isAuthenticated() : "N/A"));
            logger.info("Authentication name: " + (authentication != null ? authentication.getName() : "N/A"));
            
            if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
                logger.error("Authentication required - auth is null or not authenticated");
                throw new RuntimeException("Authentication required");
            }
            
            String email = authentication.getName();
            logger.info("Extracted email from authentication: " + email);
            
            User user = userRepository.findByEmail(email).orElseThrow(() -> {
                logger.error("User not found with email: " + email);
                return new RuntimeException("User not found with email: " + email);
            });
            
            if (user == null) {
                logger.error("User object is null");
                throw new RuntimeException("User not found");
            }
            
            logger.info("Found user with ID: " + user.getId());
            return user.getId();
        } catch (Exception e) {
            logger.error("Authentication failed: " + e.getMessage(), e);
            throw new RuntimeException("Authentication failed: " + e.getMessage());
        }
    }
}

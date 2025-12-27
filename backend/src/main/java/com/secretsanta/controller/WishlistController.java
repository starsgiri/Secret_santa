package com.secretsanta.controller;

import com.secretsanta.dto.ApiResponse;
import com.secretsanta.dto.WishlistItemDTO;
import com.secretsanta.service.FileStorageService;
import com.secretsanta.service.WishlistService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@CrossOrigin(origins = "*")
public class WishlistController {
    
    @Autowired
    private WishlistService wishlistService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @PostMapping
    public ResponseEntity<?> addWishlistItem(@Valid @RequestBody WishlistItemDTO dto,
                                             Authentication authentication) {
        try {
            WishlistItemDTO created = wishlistService.addWishlistItem(dto, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Wishlist item added", created));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PostMapping("/upload-image")
    public ResponseEntity<?> uploadWishlistImage(@RequestParam("file") MultipartFile file) {
        try {
            String fileUrl = fileStorageService.storeFile(file);
            return ResponseEntity.ok(new ApiResponse(true, "Image uploaded", fileUrl));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserWishlist(@PathVariable Long userId) {
        try {
            List<WishlistItemDTO> items = wishlistService.getUserWishlist(userId);
            return ResponseEntity.ok(new ApiResponse(true, "Wishlist retrieved", items));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/user/{userId}/group/{groupId}")
    public ResponseEntity<?> getUserWishlistForGroup(@PathVariable Long userId,
                                                     @PathVariable Long groupId) {
        try {
            List<WishlistItemDTO> items = wishlistService.getWishlistForUserInGroup(userId, groupId);
            return ResponseEntity.ok(new ApiResponse(true, "Wishlist retrieved", items));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PutMapping("/{itemId}")
    public ResponseEntity<?> updateWishlistItem(@PathVariable Long itemId,
                                               @RequestBody WishlistItemDTO dto,
                                               Authentication authentication) {
        try {
            WishlistItemDTO updated = wishlistService.updateWishlistItem(itemId, dto, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Wishlist item updated", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @DeleteMapping("/{itemId}")
    public ResponseEntity<?> deleteWishlistItem(@PathVariable Long itemId,
                                               Authentication authentication) {
        try {
            wishlistService.deleteWishlistItem(itemId, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Wishlist item deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}

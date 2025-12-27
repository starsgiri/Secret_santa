package com.secretsanta.controller;

import com.secretsanta.dto.ApiResponse;
import com.secretsanta.dto.GiftDTO;
import com.secretsanta.service.FileStorageService;
import com.secretsanta.service.GiftService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/gifts")
@CrossOrigin(origins = "*")
public class GiftController {
    
    @Autowired
    private GiftService giftService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @PostMapping
    public ResponseEntity<?> addGift(@Valid @RequestBody GiftDTO dto,
                                     Authentication authentication) {
        try {
            GiftDTO created = giftService.addGift(dto, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Gift added", created));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PostMapping("/upload-image")
    public ResponseEntity<?> uploadGiftImage(@RequestParam("file") MultipartFile file) {
        try {
            String fileUrl = fileStorageService.storeFile(file);
            return ResponseEntity.ok(new ApiResponse(true, "Image uploaded", fileUrl));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserGifts(@PathVariable Long userId) {
        try {
            List<GiftDTO> gifts = giftService.getUserGifts(userId);
            return ResponseEntity.ok(new ApiResponse(true, "Gifts retrieved", gifts));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/group/{groupId}/available")
    public ResponseEntity<?> getAvailableGiftsInGroup(@PathVariable Long groupId) {
        try {
            List<GiftDTO> gifts = giftService.getAvailableGiftsInGroup(groupId);
            return ResponseEntity.ok(new ApiResponse(true, "Available gifts retrieved", gifts));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PutMapping("/{giftId}")
    public ResponseEntity<?> updateGift(@PathVariable Long giftId,
                                       @RequestBody GiftDTO dto,
                                       Authentication authentication) {
        try {
            GiftDTO updated = giftService.updateGift(giftId, dto, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Gift updated", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @DeleteMapping("/{giftId}")
    public ResponseEntity<?> deleteGift(@PathVariable Long giftId,
                                       Authentication authentication) {
        try {
            giftService.deleteGift(giftId, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Gift deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}

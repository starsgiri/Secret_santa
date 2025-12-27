package com.secretsanta.controller;

import com.secretsanta.dto.ApiResponse;
import com.secretsanta.dto.UserProfileDTO;
import com.secretsanta.service.FileStorageService;
import com.secretsanta.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getUserProfile(@PathVariable Long userId) {
        try {
            UserProfileDTO profile = userService.getUserProfile(userId);
            return ResponseEntity.ok(new ApiResponse(true, "Profile retrieved", profile));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUserProfile(Authentication authentication) {
        try {
            var user = userService.getCurrentUser(authentication.getName());
            UserProfileDTO profile = userService.getUserProfile(user.getId());
            return ResponseEntity.ok(new ApiResponse(true, "Profile retrieved", profile));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PutMapping("/profile/{userId}")
    public ResponseEntity<?> updateUserProfile(@PathVariable Long userId,
                                               @RequestBody UserProfileDTO profileDTO,
                                               Authentication authentication) {
        try {
            var user = userService.getCurrentUser(authentication.getName());
            if (!user.getId().equals(userId)) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "You can only update your own profile"));
            }
            
            UserProfileDTO updated = userService.updateUserProfile(userId, profileDTO);
            return ResponseEntity.ok(new ApiResponse(true, "Profile updated", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PostMapping("/profile/upload-picture")
    public ResponseEntity<?> uploadProfilePicture(@RequestParam("file") MultipartFile file,
                                                   Authentication authentication) {
        try {
            var user = userService.getCurrentUser(authentication.getName());
            String fileUrl = fileStorageService.storeFile(file);
            
            UserProfileDTO profileDTO = new UserProfileDTO();
            profileDTO.setProfilePicture(fileUrl);
            
            UserProfileDTO updated = userService.updateUserProfile(user.getId(), profileDTO);
            return ResponseEntity.ok(new ApiResponse(true, "Profile picture uploaded", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}

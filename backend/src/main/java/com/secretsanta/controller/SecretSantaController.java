package com.secretsanta.controller;

import com.secretsanta.dto.ApiResponse;
import com.secretsanta.dto.SecretSantaAssignmentDTO;
import com.secretsanta.service.SecretSantaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@CrossOrigin(origins = "*")
public class SecretSantaController {
    
    @Autowired
    private SecretSantaService secretSantaService;
    
    @PostMapping("/group/{groupId}/create")
    public ResponseEntity<?> createAssignments(@PathVariable Long groupId,
                                               Authentication authentication) {
        try {
            List<SecretSantaAssignmentDTO> assignments = 
                    secretSantaService.createAssignments(groupId, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, 
                    "Secret Santa assignments created successfully", assignments));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/group/{groupId}/my-assignment")
    public ResponseEntity<?> getMyAssignment(@PathVariable Long groupId,
                                             Authentication authentication) {
        try {
            SecretSantaAssignmentDTO assignment = 
                    secretSantaService.getMyAssignment(groupId, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Assignment retrieved", assignment));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/group/{groupId}/all")
    public ResponseEntity<?> getAllAssignments(@PathVariable Long groupId,
                                               Authentication authentication) {
        try {
            List<SecretSantaAssignmentDTO> assignments = 
                    secretSantaService.getAllAssignmentsForGroup(groupId, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "All assignments retrieved", assignments));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}

package com.secretsanta.controller;

import com.secretsanta.dto.ApiResponse;
import com.secretsanta.dto.GroupDTO;
import com.secretsanta.service.GroupService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@CrossOrigin(origins = "*")
public class GroupController {
    
    @Autowired
    private GroupService groupService;
    
    @PostMapping
    public ResponseEntity<?> createGroup(@Valid @RequestBody GroupDTO groupDTO,
                                         Authentication authentication) {
        try {
            GroupDTO created = groupService.createGroup(groupDTO, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Group created successfully", created));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PostMapping("/join/{inviteCode}")
    public ResponseEntity<?> joinGroup(@PathVariable String inviteCode,
                                       Authentication authentication) {
        try {
            GroupDTO group = groupService.joinGroup(inviteCode, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Successfully joined group", group));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getUserGroups(Authentication authentication) {
        try {
            List<GroupDTO> groups = groupService.getUserGroups(authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Groups retrieved", groups));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/{groupId}")
    public ResponseEntity<?> getGroup(@PathVariable Long groupId) {
        try {
            GroupDTO group = groupService.getGroupById(groupId);
            return ResponseEntity.ok(new ApiResponse(true, "Group retrieved", group));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PutMapping("/{groupId}")
    public ResponseEntity<?> updateGroup(@PathVariable Long groupId,
                                         @RequestBody GroupDTO groupDTO,
                                         Authentication authentication) {
        try {
            GroupDTO updated = groupService.updateGroup(groupId, groupDTO, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Group updated", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}

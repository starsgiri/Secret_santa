package com.secretsanta.service;

import com.secretsanta.dto.SecretSantaAssignmentDTO;
import com.secretsanta.entity.Group;
import com.secretsanta.entity.SecretSantaAssignment;
import com.secretsanta.entity.User;
import com.secretsanta.repository.GroupRepository;
import com.secretsanta.repository.SecretSantaAssignmentRepository;
import com.secretsanta.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SecretSantaService {
    
    @Autowired
    private SecretSantaAssignmentRepository assignmentRepository;
    
    @Autowired
    private GroupRepository groupRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Creates Secret Santa assignments for a group
     * Each member gets assigned exactly one other member to give a gift to
     * No one can be assigned to themselves
     */
    @Transactional
    public List<SecretSantaAssignmentDTO> createAssignments(Long groupId, String username) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        
        User admin = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!group.getAdmin().equals(admin)) {
            throw new RuntimeException("Only group admin can create assignments");
        }
        
        if (group.getAssignmentDone()) {
            throw new RuntimeException("Assignments have already been created for this group");
        }
        
        List<User> members = new ArrayList<>(group.getMembers());
        
        if (members.size() < 2) {
            throw new RuntimeException("Need at least 2 members to create assignments");
        }
        
        // Shuffle and create circular assignments to ensure everyone gives and receives
        List<User> shuffledMembers = new ArrayList<>(members);
        Collections.shuffle(shuffledMembers);
        
        List<SecretSantaAssignment> assignments = new ArrayList<>();
        
        for (int i = 0; i < shuffledMembers.size(); i++) {
            User giver = shuffledMembers.get(i);
            User receiver = shuffledMembers.get((i + 1) % shuffledMembers.size());
            
            SecretSantaAssignment assignment = new SecretSantaAssignment();
            assignment.setGroup(group);
            assignment.setGiver(giver);
            assignment.setReceiver(receiver);
            assignment.setIsRevealed(false);
            
            assignments.add(assignment);
        }
        
        assignmentRepository.saveAll(assignments);
        
        group.setAssignmentDone(true);
        groupRepository.save(group);
        
        return assignments.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    public SecretSantaAssignmentDTO getMyAssignment(Long groupId, String username) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        SecretSantaAssignment assignment = assignmentRepository.findByGroupAndGiver(group, user)
                .orElseThrow(() -> new RuntimeException("Assignment not found. Assignments may not have been created yet."));
        
        return mapToDTO(assignment);
    }
    
    public List<SecretSantaAssignmentDTO> getAllAssignmentsForGroup(Long groupId, String username) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!group.getAdmin().equals(user)) {
            throw new RuntimeException("Only group admin can view all assignments");
        }
        
        List<SecretSantaAssignment> assignments = assignmentRepository.findByGroup(group);
        return assignments.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    private SecretSantaAssignmentDTO mapToDTO(SecretSantaAssignment assignment) {
        SecretSantaAssignmentDTO dto = new SecretSantaAssignmentDTO();
        dto.setId(assignment.getId());
        dto.setGroupId(assignment.getGroup().getId());
        dto.setGroupName(assignment.getGroup().getName());
        dto.setGiverId(assignment.getGiver().getId());
        dto.setGiverName(assignment.getGiver().getFullName());
        dto.setReceiverId(assignment.getReceiver().getId());
        dto.setReceiverName(assignment.getReceiver().getFullName());
        dto.setIsRevealed(assignment.getIsRevealed());
        return dto;
    }
}

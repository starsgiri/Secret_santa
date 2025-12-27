package com.secretsanta.service;

import com.secretsanta.dto.GroupDTO;
import com.secretsanta.entity.Group;
import com.secretsanta.entity.User;
import com.secretsanta.repository.GroupRepository;
import com.secretsanta.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GroupService {
    
    @Autowired
    private GroupRepository groupRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Transactional
    public GroupDTO createGroup(GroupDTO groupDTO, String username) {
        User admin = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Group group = new Group();
        group.setName(groupDTO.getName());
        group.setDescription(groupDTO.getDescription());
        group.setAdmin(admin);
        group.setInviteCode(generateInviteCode());
        group.setEventDate(groupDTO.getEventDate());
        group.setMaxGiftValue(groupDTO.getMaxGiftValue());
        group.setIsActive(true);
        group.setAssignmentDone(false);
        group.getMembers().add(admin);
        
        group = groupRepository.save(group);
        return mapToDTO(group);
    }
    
    @Transactional
    public GroupDTO joinGroup(String inviteCode, String username) {
        Group group = groupRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new RuntimeException("Invalid invite code"));
        
        if (!group.getIsActive()) {
            throw new RuntimeException("This group is no longer active");
        }
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (group.getMembers().contains(user)) {
            throw new RuntimeException("You are already a member of this group");
        }
        
        group.getMembers().add(user);
        group = groupRepository.save(group);
        
        return mapToDTO(group);
    }
    
    public List<GroupDTO> getUserGroups(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Group> groups = groupRepository.findByMembersContaining(user);
        return groups.stream().map(this::mapToDTO).collect(Collectors.toList());
    }
    
    public GroupDTO getGroupById(Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        return mapToDTO(group);
    }
    
    @Transactional
    public GroupDTO updateGroup(Long groupId, GroupDTO groupDTO, String username) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!group.getAdmin().equals(user)) {
            throw new RuntimeException("Only group admin can update group details");
        }
        
        if (groupDTO.getName() != null) {
            group.setName(groupDTO.getName());
        }
        if (groupDTO.getDescription() != null) {
            group.setDescription(groupDTO.getDescription());
        }
        if (groupDTO.getEventDate() != null) {
            group.setEventDate(groupDTO.getEventDate());
        }
        if (groupDTO.getMaxGiftValue() != null) {
            group.setMaxGiftValue(groupDTO.getMaxGiftValue());
        }
        
        group = groupRepository.save(group);
        return mapToDTO(group);
    }
    
    private String generateInviteCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private GroupDTO mapToDTO(Group group) {
        GroupDTO dto = new GroupDTO();
        dto.setId(group.getId());
        dto.setName(group.getName());
        dto.setDescription(group.getDescription());
        dto.setAdminId(group.getAdmin().getId());
        dto.setAdminName(group.getAdmin().getFullName());
        dto.setInviteCode(group.getInviteCode());
        dto.setEventDate(group.getEventDate());
        dto.setIsActive(group.getIsActive());
        dto.setAssignmentDone(group.getAssignmentDone());
        dto.setMaxGiftValue(group.getMaxGiftValue());
        dto.setMemberCount(group.getMembers().size());
        dto.setCreatedAt(group.getCreatedAt());
        return dto;
    }
}

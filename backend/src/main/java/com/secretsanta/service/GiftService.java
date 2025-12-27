package com.secretsanta.service;

import com.secretsanta.dto.GiftDTO;
import com.secretsanta.entity.Gift;
import com.secretsanta.entity.Group;
import com.secretsanta.entity.User;
import com.secretsanta.repository.GiftRepository;
import com.secretsanta.repository.GroupRepository;
import com.secretsanta.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GiftService {
    
    @Autowired
    private GiftRepository giftRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private GroupRepository groupRepository;
    
    @Transactional
    public GiftDTO addGift(GiftDTO dto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Gift gift = new Gift();
        gift.setUser(user);
        gift.setTitle(dto.getTitle());
        gift.setDescription(dto.getDescription());
        gift.setImageUrl(dto.getImageUrl());
        gift.setCategory(dto.getCategory());
        gift.setEstimatedValue(dto.getEstimatedValue());
        gift.setIsAvailable(true);
        gift.setCondition(dto.getCondition());
        
        if (dto.getGroupId() != null) {
            Group group = groupRepository.findById(dto.getGroupId())
                    .orElseThrow(() -> new RuntimeException("Group not found"));
            gift.setGroup(group);
        }
        
        gift = giftRepository.save(gift);
        return mapToDTO(gift);
    }
    
    public List<GiftDTO> getUserGifts(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Gift> gifts = giftRepository.findByUser(user);
        return gifts.stream().map(this::mapToDTO).collect(Collectors.toList());
    }
    
    public List<GiftDTO> getAvailableGiftsInGroup(Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        
        List<Gift> gifts = giftRepository.findByGroupAndIsAvailableTrue(group);
        return gifts.stream().map(this::mapToDTO).collect(Collectors.toList());
    }
    
    @Transactional
    public GiftDTO updateGift(Long giftId, GiftDTO dto, String username) {
        Gift gift = giftRepository.findById(giftId)
                .orElseThrow(() -> new RuntimeException("Gift not found"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!gift.getUser().equals(user)) {
            throw new RuntimeException("You can only update your own gifts");
        }
        
        if (dto.getTitle() != null) {
            gift.setTitle(dto.getTitle());
        }
        if (dto.getDescription() != null) {
            gift.setDescription(dto.getDescription());
        }
        if (dto.getImageUrl() != null) {
            gift.setImageUrl(dto.getImageUrl());
        }
        if (dto.getCategory() != null) {
            gift.setCategory(dto.getCategory());
        }
        if (dto.getEstimatedValue() != null) {
            gift.setEstimatedValue(dto.getEstimatedValue());
        }
        if (dto.getIsAvailable() != null) {
            gift.setIsAvailable(dto.getIsAvailable());
        }
        if (dto.getCondition() != null) {
            gift.setCondition(dto.getCondition());
        }
        
        gift = giftRepository.save(gift);
        return mapToDTO(gift);
    }
    
    @Transactional
    public void deleteGift(Long giftId, String username) {
        Gift gift = giftRepository.findById(giftId)
                .orElseThrow(() -> new RuntimeException("Gift not found"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!gift.getUser().equals(user)) {
            throw new RuntimeException("You can only delete your own gifts");
        }
        
        giftRepository.delete(gift);
    }
    
    private GiftDTO mapToDTO(Gift gift) {
        GiftDTO dto = new GiftDTO();
        dto.setId(gift.getId());
        dto.setUserId(gift.getUser().getId());
        dto.setGroupId(gift.getGroup() != null ? gift.getGroup().getId() : null);
        dto.setTitle(gift.getTitle());
        dto.setDescription(gift.getDescription());
        dto.setImageUrl(gift.getImageUrl());
        dto.setCategory(gift.getCategory());
        dto.setEstimatedValue(gift.getEstimatedValue());
        dto.setIsAvailable(gift.getIsAvailable());
        dto.setCondition(gift.getCondition());
        return dto;
    }
}

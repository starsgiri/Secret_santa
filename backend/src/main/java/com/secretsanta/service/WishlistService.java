package com.secretsanta.service;

import com.secretsanta.dto.WishlistItemDTO;
import com.secretsanta.entity.Group;
import com.secretsanta.entity.User;
import com.secretsanta.entity.WishlistItem;
import com.secretsanta.repository.GroupRepository;
import com.secretsanta.repository.UserRepository;
import com.secretsanta.repository.WishlistItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WishlistService {
    
    @Autowired
    private WishlistItemRepository wishlistRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private GroupRepository groupRepository;
    
    @Transactional
    public WishlistItemDTO addWishlistItem(WishlistItemDTO dto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        WishlistItem item = new WishlistItem();
        item.setUser(user);
        item.setTitle(dto.getTitle());
        item.setDescription(dto.getDescription());
        item.setImageUrl(dto.getImageUrl());
        item.setCategory(dto.getCategory());
        item.setEstimatedPrice(dto.getEstimatedPrice());
        item.setPriority(dto.getPriority());
        
        if (dto.getGroupId() != null) {
            Group group = groupRepository.findById(dto.getGroupId())
                    .orElseThrow(() -> new RuntimeException("Group not found"));
            item.setGroup(group);
        }
        
        item = wishlistRepository.save(item);
        return mapToDTO(item);
    }
    
    public List<WishlistItemDTO> getUserWishlist(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<WishlistItem> items = wishlistRepository.findByUser(user);
        return items.stream().map(this::mapToDTO).collect(Collectors.toList());
    }
    
    public List<WishlistItemDTO> getWishlistForUserInGroup(Long userId, Long groupId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        
        List<WishlistItem> items = wishlistRepository.findByUserAndGroup(user, group);
        return items.stream().map(this::mapToDTO).collect(Collectors.toList());
    }
    
    @Transactional
    public WishlistItemDTO updateWishlistItem(Long itemId, WishlistItemDTO dto, String username) {
        WishlistItem item = wishlistRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Wishlist item not found"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!item.getUser().equals(user)) {
            throw new RuntimeException("You can only update your own wishlist items");
        }
        
        if (dto.getTitle() != null) {
            item.setTitle(dto.getTitle());
        }
        if (dto.getDescription() != null) {
            item.setDescription(dto.getDescription());
        }
        if (dto.getImageUrl() != null) {
            item.setImageUrl(dto.getImageUrl());
        }
        if (dto.getCategory() != null) {
            item.setCategory(dto.getCategory());
        }
        if (dto.getEstimatedPrice() != null) {
            item.setEstimatedPrice(dto.getEstimatedPrice());
        }
        if (dto.getPriority() != null) {
            item.setPriority(dto.getPriority());
        }
        
        item = wishlistRepository.save(item);
        return mapToDTO(item);
    }
    
    @Transactional
    public void deleteWishlistItem(Long itemId, String username) {
        WishlistItem item = wishlistRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Wishlist item not found"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!item.getUser().equals(user)) {
            throw new RuntimeException("You can only delete your own wishlist items");
        }
        
        wishlistRepository.delete(item);
    }
    
    private WishlistItemDTO mapToDTO(WishlistItem item) {
        WishlistItemDTO dto = new WishlistItemDTO();
        dto.setId(item.getId());
        dto.setUserId(item.getUser().getId());
        dto.setGroupId(item.getGroup() != null ? item.getGroup().getId() : null);
        dto.setTitle(item.getTitle());
        dto.setDescription(item.getDescription());
        dto.setImageUrl(item.getImageUrl());
        dto.setCategory(item.getCategory());
        dto.setEstimatedPrice(item.getEstimatedPrice());
        dto.setPriority(item.getPriority());
        return dto;
    }
}

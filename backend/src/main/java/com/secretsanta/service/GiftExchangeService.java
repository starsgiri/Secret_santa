package com.secretsanta.service;

import com.secretsanta.dto.GiftExchangeDTO;
import com.secretsanta.entity.*;
import com.secretsanta.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GiftExchangeService {
    
    @Autowired
    private GiftExchangeRepository exchangeRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private GroupRepository groupRepository;
    
    @Autowired
    private GiftRepository giftRepository;
    
    @Autowired
    private WishlistItemRepository wishlistRepository;
    
    @Transactional
    public GiftExchangeDTO proposeExchange(Long groupId, Long receiverId, Long proposedGiftId, 
                                           Long desiredWishlistItemId, String message, String username) {
        User proposer = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));
        
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));
        
        Gift proposedGift = giftRepository.findById(proposedGiftId)
                .orElseThrow(() -> new RuntimeException("Gift not found"));
        
        WishlistItem desiredItem = wishlistRepository.findById(desiredWishlistItemId)
                .orElseThrow(() -> new RuntimeException("Wishlist item not found"));
        
        if (!proposedGift.getUser().equals(proposer)) {
            throw new RuntimeException("You can only propose your own gifts");
        }
        
        if (!desiredItem.getUser().equals(receiver)) {
            throw new RuntimeException("Desired item must belong to the receiver");
        }
        
        GiftExchange exchange = new GiftExchange();
        exchange.setGroup(group);
        exchange.setProposer(proposer);
        exchange.setReceiver(receiver);
        exchange.setProposedGift(proposedGift);
        exchange.setDesiredWishlistItem(desiredItem);
        exchange.setStatus(GiftExchange.ExchangeStatus.PENDING);
        exchange.setMessage(message);
        
        exchange = exchangeRepository.save(exchange);
        return mapToDTO(exchange);
    }
    
    @Transactional
    public GiftExchangeDTO respondToExchange(Long exchangeId, boolean accept, String username) {
        GiftExchange exchange = exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new RuntimeException("Exchange not found"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (!exchange.getReceiver().equals(user)) {
            throw new RuntimeException("Only the receiver can respond to this exchange");
        }
        
        if (!exchange.getStatus().equals(GiftExchange.ExchangeStatus.PENDING)) {
            throw new RuntimeException("This exchange has already been responded to");
        }
        
        if (accept) {
            exchange.setStatus(GiftExchange.ExchangeStatus.ACCEPTED);
        } else {
            exchange.setStatus(GiftExchange.ExchangeStatus.REJECTED);
        }
        
        exchange = exchangeRepository.save(exchange);
        return mapToDTO(exchange);
    }
    
    public List<GiftExchangeDTO> getMyPendingExchanges(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<GiftExchange> exchanges = exchangeRepository.findByReceiverAndStatus(
                user, GiftExchange.ExchangeStatus.PENDING);
        
        return exchanges.stream().map(this::mapToDTO).collect(Collectors.toList());
    }
    
    public List<GiftExchangeDTO> getMyProposedExchanges(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<GiftExchange> exchanges = exchangeRepository.findByProposer(user);
        return exchanges.stream().map(this::mapToDTO).collect(Collectors.toList());
    }
    
    private GiftExchangeDTO mapToDTO(GiftExchange exchange) {
        GiftExchangeDTO dto = new GiftExchangeDTO();
        dto.setId(exchange.getId());
        dto.setGroupId(exchange.getGroup().getId());
        dto.setProposerId(exchange.getProposer().getId());
        dto.setProposerName(exchange.getProposer().getFullName());
        dto.setReceiverId(exchange.getReceiver().getId());
        dto.setReceiverName(exchange.getReceiver().getFullName());
        
        if (exchange.getProposedGift() != null) {
            dto.setProposedGiftId(exchange.getProposedGift().getId());
            dto.setProposedGiftTitle(exchange.getProposedGift().getTitle());
        }
        
        if (exchange.getDesiredWishlistItem() != null) {
            dto.setDesiredWishlistItemId(exchange.getDesiredWishlistItem().getId());
            dto.setDesiredWishlistItemTitle(exchange.getDesiredWishlistItem().getTitle());
        }
        
        dto.setStatus(exchange.getStatus().name());
        dto.setMessage(exchange.getMessage());
        return dto;
    }
}

package com.secretsanta.controller;

import com.secretsanta.dto.ApiResponse;
import com.secretsanta.dto.GiftExchangeDTO;
import com.secretsanta.service.GiftExchangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exchanges")
@CrossOrigin(origins = "*")
public class GiftExchangeController {
    
    @Autowired
    private GiftExchangeService exchangeService;
    
    @PostMapping("/propose")
    public ResponseEntity<?> proposeExchange(@RequestParam Long groupId,
                                             @RequestParam Long receiverId,
                                             @RequestParam Long proposedGiftId,
                                             @RequestParam Long desiredWishlistItemId,
                                             @RequestParam(required = false) String message,
                                             Authentication authentication) {
        try {
            GiftExchangeDTO exchange = exchangeService.proposeExchange(
                    groupId, receiverId, proposedGiftId, desiredWishlistItemId, 
                    message, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Exchange proposal sent", exchange));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PostMapping("/{exchangeId}/respond")
    public ResponseEntity<?> respondToExchange(@PathVariable Long exchangeId,
                                               @RequestParam boolean accept,
                                               Authentication authentication) {
        try {
            GiftExchangeDTO exchange = exchangeService.respondToExchange(
                    exchangeId, accept, authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, 
                    accept ? "Exchange accepted" : "Exchange rejected", exchange));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/pending")
    public ResponseEntity<?> getMyPendingExchanges(Authentication authentication) {
        try {
            List<GiftExchangeDTO> exchanges = exchangeService.getMyPendingExchanges(authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Pending exchanges retrieved", exchanges));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @GetMapping("/proposed")
    public ResponseEntity<?> getMyProposedExchanges(Authentication authentication) {
        try {
            List<GiftExchangeDTO> exchanges = exchangeService.getMyProposedExchanges(authentication.getName());
            return ResponseEntity.ok(new ApiResponse(true, "Proposed exchanges retrieved", exchanges));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, e.getMessage()));
        }
    }
}

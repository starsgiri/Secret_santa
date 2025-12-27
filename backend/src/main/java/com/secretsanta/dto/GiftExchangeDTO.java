package com.secretsanta.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GiftExchangeDTO {
    private Long id;
    private Long groupId;
    private Long proposerId;
    private String proposerName;
    private Long receiverId;
    private String receiverName;
    private Long proposedGiftId;
    private String proposedGiftTitle;
    private Long desiredWishlistItemId;
    private String desiredWishlistItemTitle;
    private String status;
    private String message;
}

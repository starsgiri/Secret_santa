package com.secretsanta.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GiftDTO {
    private Long id;
    
    @NotNull(message = "User ID is required")
    private Long userId;
    
    private Long groupId;
    
    @NotNull(message = "Title is required")
    private String title;
    
    private String description;
    private String imageUrl;
    private String category;
    private Double estimatedValue;
    private Boolean isAvailable;
    private String condition;
}

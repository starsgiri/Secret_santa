package com.secretsanta.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupDTO {
    private Long id;
    
    @NotBlank(message = "Group name is required")
    private String name;
    
    private String description;
    private Long adminId;
    private String adminName;
    private String inviteCode;
    private LocalDateTime eventDate;
    private Boolean isActive;
    private Boolean assignmentDone;
    private Double maxGiftValue;
    private Integer memberCount;
    private LocalDateTime createdAt;
}

package com.secretsanta.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SecretSantaAssignmentDTO {
    private Long id;
    private Long groupId;
    private String groupName;
    private Long giverId;
    private String giverName;
    private Long receiverId;
    private String receiverName;
    private Boolean isRevealed;
}

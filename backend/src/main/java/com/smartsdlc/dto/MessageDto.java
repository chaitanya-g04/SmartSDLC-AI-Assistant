package com.smartsdlc.dto;

import com.smartsdlc.model.MessageRole;
import com.smartsdlc.model.TaskType;
import java.time.Instant;

public record MessageDto(
        Long id,
        MessageRole role,
        TaskType taskType,
        String language,
        String content,
        Instant createdAt
) {
}

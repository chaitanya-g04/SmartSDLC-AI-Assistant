package com.smartsdlc.dto;

import com.smartsdlc.model.TaskType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @Size(max = 36) String conversationId,
        @NotNull TaskType taskType,
        @Size(min = 1, max = 30) String language,
        @Size(max = 5000) String prompt,
        @Size(max = 20000) String code
) {
}

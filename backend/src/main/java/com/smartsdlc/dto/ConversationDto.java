package com.smartsdlc.dto;

import java.time.Instant;

public record ConversationDto(
        String id,
        String title,
        Instant updatedAt
) {
}

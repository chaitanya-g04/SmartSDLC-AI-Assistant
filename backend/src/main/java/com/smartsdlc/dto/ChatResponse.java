package com.smartsdlc.dto;

public record ChatResponse(
        String conversationId,
        String title,
        MessageDto userMessage,
        MessageDto assistantMessage
) {
}

package com.smartsdlc.controller;

import com.smartsdlc.ai.AssistantProvider;
import com.smartsdlc.dto.ChatRequest;
import com.smartsdlc.dto.ChatResponse;
import com.smartsdlc.dto.ConversationDto;
import com.smartsdlc.dto.MessageDto;
import com.smartsdlc.service.ChatAssistantService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ChatController {
    private final ChatAssistantService chatService;
    private final AssistantProvider assistantProvider;
    private final String aiMode;

    public ChatController(ChatAssistantService chatService,
                          AssistantProvider assistantProvider,
                          @Value("${app.ai.mode:demo}") String aiMode) {
        this.chatService = chatService;
        this.assistantProvider = assistantProvider;
        this.aiMode = aiMode;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "aiMode", aiMode, "provider", assistantProvider.name());
    }

    @PostMapping("/chat")
    @ResponseStatus(HttpStatus.OK)
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return chatService.chat(request);
    }

    @GetMapping("/conversations")
    public List<ConversationDto> conversations() {
        return chatService.listConversations();
    }

    @GetMapping("/conversations/{id}/messages")
    public List<MessageDto> messages(@PathVariable String id) {
        return chatService.getMessages(id);
    }

    @DeleteMapping("/conversations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteConversation(@PathVariable String id) {
        chatService.deleteConversation(id);
    }
}

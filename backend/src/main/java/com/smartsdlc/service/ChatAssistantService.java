package com.smartsdlc.service;

import com.smartsdlc.ai.AssistantProvider;
import com.smartsdlc.dto.ChatRequest;
import com.smartsdlc.dto.ChatResponse;
import com.smartsdlc.dto.ConversationDto;
import com.smartsdlc.dto.MessageDto;
import com.smartsdlc.entity.ChatMessage;
import com.smartsdlc.entity.Conversation;
import com.smartsdlc.model.MessageRole;
import com.smartsdlc.model.TaskType;
import com.smartsdlc.repository.ChatMessageRepository;
import com.smartsdlc.repository.ConversationRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatAssistantService {
    private final AssistantProvider assistantProvider;
    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;

    public ChatAssistantService(AssistantProvider assistantProvider,
                                ConversationRepository conversationRepository,
                                ChatMessageRepository messageRepository) {
        this.assistantProvider = assistantProvider;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    @Transactional
    public ChatResponse chat(ChatRequest request) {
        validateRequest(request);
        String language = request.language() == null || request.language().isBlank()
                ? "Java" : request.language().trim();
        String prompt = trim(request.prompt());
        String code = trim(request.code());

        Conversation conversation;
        if (request.conversationId() == null || request.conversationId().isBlank()) {
            String titleSource = !prompt.isBlank() ? prompt : code;
            conversation = conversationRepository.save(new Conversation(makeTitle(titleSource)));
        } else {
            conversation = conversationRepository.findById(request.conversationId())
                    .orElseThrow(() -> new IllegalArgumentException("Conversation not found."));
        }

        String conversationContext = buildRecentContext(conversation.getId());

        String userContent = prompt;
        if (!code.isBlank()) {
            userContent = (prompt.isBlank() ? "Please review this code." : prompt)
                    + "\n\nSubmitted code:\n" + code;
        }
        ChatMessage userMessage = messageRepository.save(new ChatMessage(
                conversation, MessageRole.USER, request.taskType(), language, userContent));

        String answer = assistantProvider.answer(request.taskType(), language, prompt, code, conversationContext);
        if (answer == null || answer.isBlank()) {
            throw new IllegalStateException("The assistant provider returned an empty response.");
        }
        ChatMessage assistantMessage = messageRepository.save(new ChatMessage(
                conversation, MessageRole.ASSISTANT, request.taskType(), language, answer));

        conversation.touch();
        conversationRepository.save(conversation);

        return new ChatResponse(conversation.getId(), conversation.getTitle(),
                toDto(userMessage), toDto(assistantMessage));
    }

    @Transactional(readOnly = true)
    public List<ConversationDto> listConversations() {
        return conversationRepository.findAllByOrderByUpdatedAtDesc().stream()
                .map(c -> new ConversationDto(c.getId(), c.getTitle(), c.getUpdatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MessageDto> getMessages(String conversationId) {
        if (!conversationRepository.existsById(conversationId)) {
            throw new IllegalArgumentException("Conversation not found.");
        }
        return messageRepository.findByConversation_IdOrderByCreatedAtAscIdAsc(conversationId)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public void deleteConversation(String conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException("Conversation not found."));
        messageRepository.deleteByConversation_Id(conversationId);
        conversationRepository.delete(conversation);
    }

    private void validateRequest(ChatRequest request) {
        if (request.taskType() == null) throw new IllegalArgumentException("Select a task.");
        if (request.taskType() == TaskType.GENERATE && trim(request.prompt()).isBlank()) {
            throw new IllegalArgumentException("Enter a requirement for code generation.");
        }
        if (request.taskType() != TaskType.GENERATE && trim(request.code()).isBlank()) {
            throw new IllegalArgumentException("Paste code for this task.");
        }
        if (trim(request.prompt()).isBlank() && trim(request.code()).isBlank()) {
            throw new IllegalArgumentException("Enter a prompt or paste code.");
        }
    }


    private String buildRecentContext(String conversationId) {
        List<ChatMessage> previous = messageRepository.findByConversation_IdOrderByCreatedAtAscIdAsc(conversationId);
        int start = Math.max(0, previous.size() - 8);
        String context = previous.subList(start, previous.size()).stream()
                .map(message -> message.getRole() + ": " + message.getContent())
                .collect(Collectors.joining("\n\n"));
        if (context.length() > 12000) {
            context = context.substring(context.length() - 12000);
        }
        return context;
    }

    private String makeTitle(String source) {
        String clean = source.replaceAll("\\s+", " ").trim();
        if (clean.isBlank()) return "New conversation";
        return clean.length() > 55 ? clean.substring(0, 52) + "..." : clean;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private MessageDto toDto(ChatMessage message) {
        return new MessageDto(message.getId(), message.getRole(), message.getTaskType(),
                message.getLanguage(), message.getContent(), message.getCreatedAt());
    }
}

package com.smartsdlc.repository;

import com.smartsdlc.entity.ChatMessage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByConversation_IdOrderByCreatedAtAscIdAsc(String conversationId);
    void deleteByConversation_Id(String conversationId);
}

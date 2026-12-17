package com.smartsdlc.ai;

import com.smartsdlc.model.TaskType;

public interface AssistantProvider {
    String answer(TaskType taskType, String language, String prompt, String code, String conversationContext);
    String name();
}

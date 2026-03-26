package com.lifebalance.ai.provider;

import com.lifebalance.chat.entity.ChatMessage;

import java.util.List;

public interface AiProvider {
    String chat(List<ChatMessage> history, String systemPrompt);
}

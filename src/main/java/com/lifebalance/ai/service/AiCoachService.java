package com.lifebalance.ai.service;

import com.lifebalance.ai.dto.ChatMessageRequest;
import com.lifebalance.ai.dto.ChatMessageResponse;
import com.lifebalance.ai.entity.UserAiContext;
import com.lifebalance.ai.enums.AiRole;
import com.lifebalance.ai.provider.AiProvider;
import com.lifebalance.ai.repository.UserAiContextRepository;
import com.lifebalance.chat.entity.ChatMessage;
import com.lifebalance.chat.repository.ChatMessageRepository;
import com.lifebalance.user.entity.User;
import com.lifebalance.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AiCoachService {

    private final AiProvider aiProvider;
    private final AiContextPromptBuilder promptBuilder;
    private final UserAiContextRepository contextRepo;
    private final UserRepository userRepo;
    private final ChatMessageRepository chatRepo;
    private final UserContextSummaryService contextService;

    public ChatMessageResponse chat(Long userId, ChatMessageRequest req) {
        try {
            // 1. Load UserAiContext
            UserAiContext context = contextRepo.findByUserId(userId)
                .orElseGet(() -> {
                    contextService.refreshForUser(userId);
                    return contextRepo.findByUserId(userId)
                        .orElseThrow(() -> new RuntimeException("Failed to create user context"));
                });

            // 2. Load User to get name
            User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

            // 3. Build systemPrompt
            String systemPrompt = promptBuilder.buildSystemPrompt(context, user.getName());

            // 4. Load last 20 chat messages
            List<ChatMessage> history = chatRepo.findTop20ByUserIdOrderByCreatedAtAsc(userId);

            // 5. Save user's message
            ChatMessage userMessage = new ChatMessage();
            userMessage.setUser(user);
            userMessage.setRole(AiRole.USER);
            userMessage.setMessage(req.message());
            userMessage.setCreatedAt(Instant.now());
            chatRepo.save(userMessage);

            // 6. Call AI provider
            String aiResponse = aiProvider.chat(history, systemPrompt);

            // 7. Save AI response
            ChatMessage aiMessage = new ChatMessage();
            aiMessage.setUser(user);
            aiMessage.setRole(AiRole.ASSISTANT);
            aiMessage.setMessage(aiResponse);
            aiMessage.setCreatedAt(Instant.now());
            chatRepo.save(aiMessage);

            // 8. Return response
            return new ChatMessageResponse("ASSISTANT", aiResponse, aiMessage.getCreatedAt());

        } catch (Exception e) {
            throw new RuntimeException("Failed to process chat message", e);
        }
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getChatHistory(Long userId) {
        return chatRepo.findTop20ByUserIdOrderByCreatedAtAsc(userId)
            .stream()
            .map(msg -> new ChatMessageResponse(
                msg.getRole().name(),
                msg.getMessage(),
                msg.getCreatedAt()
            ))
            .collect(Collectors.toList());
    }
}

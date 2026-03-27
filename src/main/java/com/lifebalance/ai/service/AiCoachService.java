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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
@Slf4j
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

        log.debug("Chat request received for userId={}", userId);

        try {
            // 1. Load UserAiContext
            UserAiContext context = contextRepo.findByUserId(userId)
                    .orElseGet(() -> {
                        log.info("User context not found. Generating new context for userId={}", userId);
                        contextService.refreshForUser(userId);
                        return contextRepo.findByUserId(userId)
                                .orElseThrow(() -> {
                                    log.error("Failed to create user context for userId={}", userId);
                                    return new RuntimeException("Failed to create user context");
                                });
                    });

            // 2. Load User
            User user = userRepo.findById(userId)
                    .orElseThrow(() -> {
                        log.warn("User not found for userId={}", userId);
                        return new RuntimeException("User not found");
                    });

            // 3. Build system prompt
            String systemPrompt = promptBuilder.buildSystemPrompt(context, user.getName());
            log.debug("System prompt generated for userId={}", userId);

            // 4. Load chat history
            List<ChatMessage> history = chatRepo.findTop20ByUserIdOrderByCreatedAtAsc(userId);
            log.debug("Loaded chat history size={} for userId={}", history.size(), userId);

            // 5. Save user message
            ChatMessage userMessage = new ChatMessage();
            userMessage.setUser(user);
            userMessage.setRole(AiRole.USER);
            userMessage.setMessage(req.message()); // do NOT log message content
            userMessage.setCreatedAt(Instant.now());
            chatRepo.save(userMessage);

            // 6. Call AI provider
            String aiResponse = aiProvider.chat(history, systemPrompt);
            log.info("AI response generated for userId={}", userId);

            // 7. Save AI response
            ChatMessage aiMessage = new ChatMessage();
            aiMessage.setUser(user);
            aiMessage.setRole(AiRole.ASSISTANT);
            aiMessage.setMessage(aiResponse); // do NOT log response content
            aiMessage.setCreatedAt(Instant.now());
            chatRepo.save(aiMessage);

            // 8. Return response
            return new ChatMessageResponse("ASSISTANT", aiResponse, aiMessage.getCreatedAt());

        } catch (Exception e) {
            log.error("Error processing chat for userId={}", userId, e);
            throw new RuntimeException("Failed to process chat message", e);
        }
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getChatHistory(Long userId) {

        log.debug("Fetching chat history for userId={}", userId);

        List<ChatMessageResponse> responses = chatRepo.findTop20ByUserIdOrderByCreatedAtAsc(userId)
                .stream()
                .map(msg -> new ChatMessageResponse(
                        msg.getRole().name(),
                        msg.getMessage(),
                        msg.getCreatedAt()
                ))
                .collect(Collectors.toList());

        log.debug("Returning {} chat messages for userId={}", responses.size(), userId);

        return responses;
    }
}
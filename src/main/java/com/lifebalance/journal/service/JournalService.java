package com.lifebalance.journal.service;

import com.lifebalance.ai.provider.AiProvider;
import com.lifebalance.ai.enums.AiRole;
import com.lifebalance.chat.entity.ChatMessage;
import com.lifebalance.exception.common_exception.ResourceNotFoundException;
import com.lifebalance.journal.dto.JournalAnalysisResult;
import com.lifebalance.journal.dto.JournalRequest;
import com.lifebalance.journal.dto.JournalResponse;
import com.lifebalance.journal.entity.Journal;
import com.lifebalance.journal.repository.JournalRepository;
import com.lifebalance.user.entity.User;
import com.lifebalance.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class JournalService {

    private final JournalRepository journalRepo;
    private final UserRepository userRepo;
    private final AiProvider aiProvider;

    public JournalResponse createEntry(Long userId, JournalRequest req) {
        User user = userRepo.getReferenceById(userId);

        Journal journal = new Journal();
        journal.setUser(user);
        journal.setContent(req.content());
        journal.setTitle(req.title());
        journal.setMood(req.mood());
        journal.setEntryDate(req.entryDate() != null
            ? req.entryDate() : LocalDate.now());

        Journal saved = journalRepo.save(journal);

        analyzeAndUpdate(saved);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<JournalResponse> getAllEntries(Long userId) {
        return journalRepo.findByUserIdOrderByEntryDateDesc(userId)
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public JournalResponse getEntry(Long userId, Long id) {
        return toResponse(findOwned(userId, id));
    }

    @Transactional(readOnly = true)
    public List<JournalResponse> getEntriesByRange(
            Long userId, LocalDate from, LocalDate to) {
        return journalRepo
            .findByUserIdAndEntryDateBetweenOrderByEntryDateDesc(userId, from, to)
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<JournalResponse> search(Long userId, String keyword) {
        if (keyword == null || keyword.isBlank()) return getAllEntries(userId);
        return journalRepo.searchByKeyword(userId, keyword.trim())
            .stream().map(this::toResponse).toList();
    }

    public JournalResponse updateEntry(Long userId, Long id, JournalRequest req) {
        Journal journal = findOwned(userId, id);
        journal.setContent(req.content());
        journal.setTitle(req.title());
        journal.setMood(req.mood());
        if (req.entryDate() != null) journal.setEntryDate(req.entryDate());

        analyzeAndUpdate(journal);

        return toResponse(journal);
    }

    public void deleteEntry(Long userId, Long id) {
        Journal journal = findOwned(userId, id);
        journalRepo.delete(journal);
    }

    private void analyzeAndUpdate(Journal journal) {
        try {
            String prompt = """
                Analyze this journal entry and return ONLY a JSON object.
                No explanation, no markdown, no code blocks.

                {
                  "detectedEmotion": "one word emotion e.g. joy/sadness/anxiety/gratitude",
                  "emotionScore": <integer 0-100, 100 = most positive>,
                  "recommendation": "one sentence of empathetic advice"
                }

                Journal entry:
                "%s"
                """.formatted(journal.getContent());

            var msg = new ChatMessage();
            msg.setRole(AiRole.USER);
            msg.setMessage(prompt);

            String raw = aiProvider.chat(List.of(msg),
                "You are an empathetic emotion analyst. Reply only with JSON.");

            String json = raw.replaceAll("```json", "")
                             .replaceAll("```", "").trim();

            JournalAnalysisResult result =
                new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(json, JournalAnalysisResult.class);

            journal.setDetectedEmotion(result.detectedEmotion());
            journal.setEmotionScore(result.emotionScore());
            journal.setAiRecommendation(result.recommendation());
            journalRepo.save(journal);

        } catch (Exception e) {
        }
    }

    private Journal findOwned(Long userId, Long id) {
        return journalRepo.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Journal entry not found"));
    }

    private JournalResponse toResponse(Journal j) {
        return new JournalResponse(
            j.getId(), j.getTitle(), j.getContent(),
            j.getMood(), j.getEntryDate(),
            j.getCreatedAt(), j.getUpdatedAt(),
            j.getDetectedEmotion(), j.getEmotionScore(),
            j.getAiRecommendation()
        );
    }
}

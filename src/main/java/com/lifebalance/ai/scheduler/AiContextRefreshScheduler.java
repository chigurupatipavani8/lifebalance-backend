package com.lifebalance.ai.scheduler;

import com.lifebalance.ai.service.UserContextSummaryService;
import com.lifebalance.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AiContextRefreshScheduler {

    private final UserContextSummaryService contextService;
    private final UserRepository userRepo;

    @Scheduled(cron = "0 0 2 * * *") // every night at 2 AM
    public void refreshAllContexts() {
        List<Long> userIds = userRepo.findAllIds();
        for (Long userId : userIds) {
            try {
                contextService.refreshForUser(userId);
            } catch (Exception e) {
                // Continue with other users even if one fails
                // In production, you'd want proper logging here
            }
        }
    }
}

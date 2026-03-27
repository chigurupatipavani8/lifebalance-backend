package com.lifebalance.journal.controller;

import com.lifebalance.journal.dto.JournalRequest;
import com.lifebalance.journal.dto.JournalResponse;
import com.lifebalance.journal.service.JournalService;
import com.lifebalance.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/journals")
@RequiredArgsConstructor
public class JournalController {

    private final JournalService journalService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JournalResponse create(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody JournalRequest req) {
        return journalService.createEntry(user.getId(), req);
    }

    @GetMapping
    public List<JournalResponse> getAll(
            @AuthenticationPrincipal UserPrincipal user) {
        return journalService.getAllEntries(user.getId());
    }

    @GetMapping("/{id}")
    public JournalResponse getOne(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id) {
        return journalService.getEntry(user.getId(), id);
    }

    @GetMapping("/range")
    public List<JournalResponse> getByRange(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return journalService.getEntriesByRange(user.getId(), from, to);
    }

    @GetMapping("/search")
    public List<JournalResponse> search(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam String keyword) {
        return journalService.search(user.getId(), keyword);
    }

    @PutMapping("/{id}")
    public JournalResponse update(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id,
            @Valid @RequestBody JournalRequest req) {
        return journalService.updateEntry(user.getId(), id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id) {
        journalService.deleteEntry(user.getId(), id);
    }
}

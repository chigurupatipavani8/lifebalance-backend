package com.lifebalance.task.controller;

import com.lifebalance.security.UserPrincipal;
import com.lifebalance.task.dto.*;
import com.lifebalance.task.enums.TaskStatus;
import com.lifebalance.task.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(@AuthenticationPrincipal UserPrincipal user,
                                   @Valid @RequestBody TaskRequest req) {
        return taskService.createTask(user.getId(), req);
    }

    @GetMapping
    public List<TaskResponse> getAllTasks(@AuthenticationPrincipal UserPrincipal user) {
        return taskService.getAllTasks(user.getId());
    }

    @GetMapping("/{id}")
    public TaskResponse getTask(@AuthenticationPrincipal UserPrincipal user,
                                @PathVariable Long id) {
        return taskService.getTask(user.getId(), id);
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(@AuthenticationPrincipal UserPrincipal user,
                                   @PathVariable Long id,
                                   @Valid @RequestBody TaskRequest req) {
        return taskService.updateTask(user.getId(), id, req);
    }

    @PatchMapping("/{id}/status")
    public TaskResponse updateStatus(@AuthenticationPrincipal UserPrincipal user,
                                     @PathVariable Long id,
                                     @Valid @RequestBody TaskStatusUpdateRequest req) {
        return taskService.updateStatus(user.getId(), id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@AuthenticationPrincipal UserPrincipal user,
                           @PathVariable Long id) {
        taskService.deleteTask(user.getId(), id);
    }

    @GetMapping("/status/{status}")
    public List<TaskResponse> getByStatus(@AuthenticationPrincipal UserPrincipal user,
                                         @PathVariable TaskStatus status) {
        return taskService.getByStatus(user.getId(), status);
    }

    @GetMapping("/overdue")
    public List<TaskResponse> getOverdue(@AuthenticationPrincipal UserPrincipal user) {
        return taskService.getOverdue(user.getId());
    }

    @GetMapping("/upcoming")
    public List<TaskResponse> getUpcoming(@AuthenticationPrincipal UserPrincipal user,
                                          @RequestParam(defaultValue = "7") int days) {
        return taskService.getUpcoming(user.getId(), days);
    }

    @GetMapping("/dashboard")
    public TaskDashboardResponse getDashboard(@AuthenticationPrincipal UserPrincipal user) {
        return taskService.getDashboard(user.getId());
    }

    @GetMapping("/summary")
    public TaskSummaryResponse getSummary(@AuthenticationPrincipal UserPrincipal user) {
        return taskService.getSummary(user.getId());
    }
}

package com.lifebalance.task.service;

import com.lifebalance.exception.common_exception.ResourceNotFoundException;
import com.lifebalance.task.dto.*;
import com.lifebalance.task.entity.Task;
import com.lifebalance.task.enums.Priority;
import com.lifebalance.task.enums.TaskStatus;
import com.lifebalance.task.repository.TaskRepository;
import com.lifebalance.user.entity.User;
import com.lifebalance.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {

    private final TaskRepository taskRepo;
    private final UserRepository userRepo;


    public TaskResponse createTask(Long userId, TaskRequest req) {`r`n        log.info("Creating task for user ID: {} with title: {}", userId, req.title());
        User user = userRepo.getById(userId);
        Task task = new Task();
        task.setTitle(req.title());
        task.setDescription(req.description());
        task.setPriority(req.priority());
        task.setStatus(TaskStatus.TODO);
        task.setDueDate(req.dueDate());
        task.setUser(user);
        return toResponse(taskRepo.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getAllTasks(Long userId) {`r`n        log.debug("Getting all tasks for user ID: {}", userId);
        return taskRepo.findByUserIdAndStatusNot(userId, TaskStatus.CANCELLED)
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(Long userId, Long taskId) {
        return toResponse(findOwned(userId, taskId));
    }

    public TaskResponse updateTask(Long userId, Long taskId, TaskRequest req) {
        Task task = findOwned(userId, taskId);
        task.setTitle(req.title());
        task.setDescription(req.description());
        task.setPriority(req.priority());
        task.setDueDate(req.dueDate());
        return toResponse(taskRepo.save(task));
    }

    public TaskResponse updateStatus(Long userId, Long taskId, TaskStatusUpdateRequest req) {`r`n        log.info("Updating status for task ID: {} to {} for user ID: {}", taskId, req.status(), userId);
        Task task = findOwned(userId, taskId);
        task.setStatus(req.status());
        
        if (req.status() == TaskStatus.DONE) {
            task.setCompletedAt(LocalDateTime.now());
        } else {
            task.setCompletedAt(null);
        }
        
        return toResponse(taskRepo.save(task));
    }

    public void deleteTask(Long userId, Long taskId) {`r`n        log.info("Deleting task ID: {} for user ID: {}", taskId, userId);
        Task task = findOwned(userId, taskId);
        taskRepo.delete(task);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getByStatus(Long userId, TaskStatus status) {
        return taskRepo.findByUserIdAndStatus(userId, status)
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getOverdue(Long userId) {
        return taskRepo.findOverdueTasks(userId, LocalDate.now())
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getUpcoming(Long userId, int days) {
        LocalDate from = LocalDate.now();
        LocalDate to = from.plusDays(days);
        return taskRepo.findUpcomingTasks(userId, from, to)
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TaskDashboardResponse getDashboard(Long userId) {
        LocalDate today = LocalDate.now();
        
        List<Task> todayTasks = taskRepo.findTodaysTasks(userId, today);
        int totalToday = todayTasks.size();
        int completedToday = (int) todayTasks.stream()
            .filter(t -> t.getStatus() == TaskStatus.DONE).count();
        
        List<Task> overdueTasks = taskRepo.findOverdueTasks(userId, today);
        int overdueCount = overdueTasks.size();
        
        int highPriorityCount = taskRepo.countByUserIdAndPriorityAndStatusNot(
            userId, Priority.HIGH, TaskStatus.DONE) +
            taskRepo.countByUserIdAndPriorityAndStatusNot(
            userId, Priority.URGENT, TaskStatus.DONE);
        
        List<TaskResponse> upcomingTasks = getUpcoming(userId, 3);
        
        return new TaskDashboardResponse(
            totalToday, completedToday, overdueCount, highPriorityCount, upcomingTasks);
    }

    @Transactional(readOnly = true)
    public TaskSummaryResponse getSummary(Long userId) {
        int totalTasks = taskRepo.findByUserIdAndStatusNot(userId, TaskStatus.CANCELLED).size();
        int completedTasks = taskRepo.countByUserIdAndStatus(userId, TaskStatus.DONE);
        int pendingTasks = taskRepo.countByUserIdAndStatus(userId, TaskStatus.TODO) +
                          taskRepo.countByUserIdAndStatus(userId, TaskStatus.IN_PROGRESS);
        int overdueTasks = taskRepo.findOverdueTasks(userId, LocalDate.now()).size();
        int highPriorityPending = taskRepo.countByUserIdAndPriorityAndStatusNot(userId, Priority.HIGH, TaskStatus.DONE) +
                                 taskRepo.countByUserIdAndPriorityAndStatusNot(userId, Priority.URGENT, TaskStatus.DONE);
        
        double completionRate = totalTasks > 0 ? (double) completedTasks / totalTasks : 0.0;
        
        return new TaskSummaryResponse(
            totalTasks, completedTasks, pendingTasks, overdueTasks, 
            highPriorityPending, completionRate);
    }

    private Task findOwned(Long userId, Long taskId) {
        return taskRepo.findByIdAndUserId(taskId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Task not found or access denied"));
    }

    private TaskResponse toResponse(Task t) {
        boolean overdue = t.getDueDate().isBefore(LocalDate.now()) && 
                         t.getStatus() != TaskStatus.DONE && 
                         t.getStatus() != TaskStatus.CANCELLED;
        
        return new TaskResponse(
            t.getId(), t.getTitle(), t.getDescription(), t.getPriority(), 
            t.getStatus(), t.getDueDate(), t.getCreatedAt(), overdue);
    }
}

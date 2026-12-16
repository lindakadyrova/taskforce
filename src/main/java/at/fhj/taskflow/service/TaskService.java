package at.fhj.taskflow.service;

import at.fhj.taskflow.model.Status;
import at.fhj.taskflow.model.StatusChange;
import at.fhj.taskflow.model.Task;
import at.fhj.taskflow.persistence.StatusChangeRepository;
import at.fhj.taskflow.persistence.TaskRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class TaskService {

    private final TaskRepository taskRepository;
    private final StatusChangeRepository statusChangeRepository;
    private final TaskValidator validator;
    private final Clock clock;

    public TaskService(
            TaskRepository taskRepository,
            StatusChangeRepository statusChangeRepository,
            TaskValidator validator,
            Clock clock) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository");
        this.statusChangeRepository =
                Objects.requireNonNull(statusChangeRepository, "statusChangeRepository");
        this.validator = Objects.requireNonNull(validator, "validator");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public Task createTask(int userId, Task task) {
        throwIfInvalid(validator.validateForCreate(task));

        LocalDateTime now = now();
        task.setId(0);
        task.setUserId(userId);
        task.setStatus(Status.OPEN);
        task.setDeleted(false);
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        Task saved = taskRepository.save(task);
        statusChangeRepository.save(
                new StatusChange(0, saved.getId(), null, Status.OPEN, now));
        return saved;
    }

    public Task updateTask(int userId, Task changes) {
        Task original = findOwnedTask(userId, changes.getId());
        throwIfInvalid(validator.validateForUpdate(changes, original));

        original.setTitle(changes.getTitle());
        original.setDescription(changes.getDescription());
        original.setPriority(changes.getPriority());
        original.setDueDate(changes.getDueDate());
        original.setUpdatedAt(now());

        return taskRepository.save(original);
    }

    public void deleteTask(int userId, int taskId) {
        Task task = findOwnedTask(userId, taskId);
        task.setDeleted(true);
        task.setUpdatedAt(now());
        taskRepository.save(task);
    }

    public Task changeStatus(int userId, int taskId, Status newStatus) {
        Objects.requireNonNull(newStatus, "newStatus");
        Task task = findOwnedTask(userId, taskId);

        Status oldStatus = task.getStatus();
        if (oldStatus == newStatus) {
            return task;
        }

        LocalDateTime now = now();
        task.setStatus(newStatus);
        task.setUpdatedAt(now);

        Task saved = taskRepository.save(task);
        statusChangeRepository.save(new StatusChange(0, taskId, oldStatus, newStatus, now));
        return saved;
    }

    public List<StatusChange> getStatusHistory(int userId, int taskId) {
        findOwnedTask(userId, taskId);
        return statusChangeRepository.findByTaskId(taskId).stream()
                .sorted(Comparator.comparing(StatusChange::getChangedAt))
                .toList();
    }

    public List<Task> getTasks(int userId) {
        return taskRepository.findActiveByUserId(userId);
    }

    private Task findOwnedTask(int userId, int taskId) {
        return taskRepository
                .findById(taskId)
                .filter(task -> task.getUserId() == userId && !task.isDeleted())
                .orElseThrow(() -> new TaskNotFoundException(taskId));
    }

    private static void throwIfInvalid(List<String> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
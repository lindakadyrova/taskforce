package at.fhj.taskflow.persistence;

import at.fhj.taskflow.model.Task;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Task save(Task task);

    Optional<Task> findById(int id);

    List<Task> findActiveByUserId(int userId);
}

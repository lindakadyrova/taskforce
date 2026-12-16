package at.fhj.taskflow.persistence;

import at.fhj.taskflow.model.StatusChange;
import java.util.List;

public interface StatusChangeRepository {
    StatusChange save(StatusChange statusChange);

    List<StatusChange> findByTaskId(int taskId);
}

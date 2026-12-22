package at.fhj.taskflow.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class StatusChangeTest {

    @Test
    void defaultConstructorCreatesStatusChange() {
        StatusChange change = new StatusChange();

        assertEquals(0, change.getId());
    }

    @Test
    void fullConstructorStoresAllValues() {
        LocalDateTime changedAt = LocalDateTime.of(2026, 12, 15, 10, 30);

        StatusChange change = new StatusChange(1, 2, Status.OPEN, Status.IN_PROGRESS, changedAt);

        assertEquals(1, change.getId());
        assertEquals(2, change.getTaskId());
        assertEquals(Status.OPEN, change.getOldStatus());
        assertEquals(Status.IN_PROGRESS, change.getNewStatus());
        assertEquals(changedAt, change.getChangedAt());
    }

    @Test
    void settersUpdateValues() {
        StatusChange change = new StatusChange();
        LocalDateTime changedAt = LocalDateTime.of(2026, 6, 1, 8, 0);

        change.setId(10);
        change.setTaskId(20);
        change.setOldStatus(Status.IN_PROGRESS);
        change.setNewStatus(Status.DONE);
        change.setChangedAt(changedAt);

        assertEquals(10, change.getId());
        assertEquals(20, change.getTaskId());
        assertEquals(Status.IN_PROGRESS, change.getOldStatus());
        assertEquals(Status.DONE, change.getNewStatus());
        assertEquals(changedAt, change.getChangedAt());
    }
}

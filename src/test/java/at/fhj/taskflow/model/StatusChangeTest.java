package at.fhj.taskflow.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class StatusChangeTest {

    @Test
    void constructorSetsAllFields() {
        LocalDateTime changedAt = LocalDateTime.of(2026, 11, 22, 10, 15);
        StatusChange change = new StatusChange(1, 7, Status.OPEN, Status.DONE, changedAt);

        assertEquals(1, change.getId());
        assertEquals(7, change.getTaskId());
        assertEquals(Status.OPEN, change.getOldStatus());
        assertEquals(Status.DONE, change.getNewStatus());
        assertEquals(changedAt, change.getChangedAt());
    }

    @Test
    void statusCanBeSetAfterCreation() {
        StatusChange change = new StatusChange();
        change.setTaskId(8);
        change.setOldStatus(Status.IN_PROGRESS);
        change.setNewStatus(Status.DONE);

        assertEquals(8, change.getTaskId());
        assertEquals(Status.IN_PROGRESS, change.getOldStatus());
        assertEquals(Status.DONE, change.getNewStatus());
    }
}

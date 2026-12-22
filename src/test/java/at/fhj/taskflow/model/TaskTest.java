package at.fhj.taskflow.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class TaskTest {

    @Test
    void defaultConstructorInitializesStatusToOpen() {
        Task task = new Task();

        assertEquals(Status.OPEN, task.getStatus());
    }

    @Test
    void fullConstructorStoresAllValues() {
        LocalDate dueDate = LocalDate.of(2026, 12, 31);

        Task task =
                new Task(
                        1,
                        2,
                        "Title",
                        "Description",
                        Priority.HIGH,
                        dueDate,
                        Status.IN_PROGRESS,
                        true);

        assertEquals(1, task.getId());
        assertEquals(2, task.getUserId());
        assertEquals("Title", task.getTitle());
        assertEquals("Description", task.getDescription());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(dueDate, task.getDueDate());
        assertEquals(Status.IN_PROGRESS, task.getStatus());
        assertTrue(task.isDeleted());
    }

    @Test
    void settersUpdateValues() {
        Task task = new Task();
        LocalDate dueDate = LocalDate.of(2026, 1, 1);

        task.setId(10);
        task.setUserId(20);
        task.setTitle("New title");
        task.setDescription("New description");
        task.setPriority(Priority.LOW);
        task.setDueDate(dueDate);
        task.setStatus(Status.DONE);
        task.setDeleted(false);

        assertEquals(10, task.getId());
        assertEquals(20, task.getUserId());
        assertEquals("New title", task.getTitle());
        assertEquals("New description", task.getDescription());
        assertEquals(Priority.LOW, task.getPriority());
        assertEquals(dueDate, task.getDueDate());
        assertEquals(Status.DONE, task.getStatus());
        assertFalse(task.isDeleted());
    }
}

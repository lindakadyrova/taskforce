package at.fhj.taskflow.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class TaskTest {

    @Test
    void newTaskStartsOpenAndNotDeleted() {
        Task task = new Task();

        assertEquals(Status.OPEN, task.getStatus());
        assertFalse(task.isDeleted());
    }

    @Test
    void settersUpdateFields() {
        Task task = new Task();
        task.setTitle("Meeting vorbereiten");
        task.setPriority(Priority.LOW);
        task.setDueDate(LocalDate.of(2026, 11, 30));
        task.setDeleted(true);

        assertEquals("Meeting vorbereiten", task.getTitle());
        assertEquals(Priority.LOW, task.getPriority());
        assertEquals(LocalDate.of(2026, 11, 30), task.getDueDate());
        assertTrue(task.isDeleted());
    }
}

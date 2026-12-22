package at.fhj.taskflow.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EnumsTest {

    @Test
    void statusHasExpectedValues() {
        assertEquals(3, Status.values().length);
        assertEquals(Status.OPEN, Status.valueOf("OPEN"));
        assertEquals(Status.IN_PROGRESS, Status.valueOf("IN_PROGRESS"));
        assertEquals(Status.DONE, Status.valueOf("DONE"));
    }

    @Test
    void priorityHasExpectedValues() {
        assertEquals(3, Priority.values().length);
        assertEquals(Priority.HIGH, Priority.valueOf("HIGH"));
        assertEquals(Priority.MEDIUM, Priority.valueOf("MEDIUM"));
        assertEquals(Priority.LOW, Priority.valueOf("LOW"));
    }
}

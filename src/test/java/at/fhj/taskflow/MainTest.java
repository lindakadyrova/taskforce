package at.fhj.taskflow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void applicationHasCorrectName() {
        assertEquals("TaskFlow", Main.getAppName());
    }
}

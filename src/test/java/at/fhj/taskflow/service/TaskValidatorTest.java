package at.fhj.taskflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import at.fhj.taskflow.model.Priority;
import at.fhj.taskflow.model.Task;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class TaskValidatorTest {

    private static final ZoneId ZONE = ZoneId.of("Europe/Vienna");
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 22);

    private final Clock clock =
            Clock.fixed(TODAY.atStartOfDay(ZONE).plusHours(10).toInstant(), ZONE);
    private final TaskValidator validator = new TaskValidator(clock);

    private Task validTask() {
        Task task = new Task();
        task.setTitle("Bericht schreiben");
        task.setPriority(Priority.HIGH);
        return task;
    }

    @Test
    void validTaskHasNoErrors() {
        assertTrue(validator.validateForCreate(validTask()).isEmpty());
    }

    @Test
    void titleWith200CharactersIsValid() {
        Task task = validTask();
        task.setTitle("a".repeat(200));

        assertTrue(validator.validateForCreate(task).isEmpty());
    }

    // US 4 - Aufgabe erstellen
    // Kriterium: Der Titel ist Pflicht und darf maximal 200 Zeichen lang sein.
    @Test
    void titleWith201CharactersIsInvalid() {
        Task task = validTask();
        task.setTitle("a".repeat(201));

        assertEquals(List.of(TaskValidator.TITLE_TOO_LONG), validator.validateForCreate(task));
    }

    // US 4 - Aufgabe erstellen
    // Kriterium: Der Titel ist Pflicht und darf maximal 200 Zeichen lang sein.
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void missingTitleIsInvalid(String title) {
        Task task = validTask();
        task.setTitle(title);

        assertEquals(List.of(TaskValidator.TITLE_REQUIRED), validator.validateForCreate(task));
    }

    @Test
    void descriptionIsOptional() {
        Task task = validTask();
        task.setDescription(null);

        assertTrue(validator.validateForCreate(task).isEmpty());
    }

    @Test
    void descriptionWith1024CharactersIsValid() {
        Task task = validTask();
        task.setDescription("b".repeat(1024));

        assertTrue(validator.validateForCreate(task).isEmpty());
    }

    // US 4 - Aufgabe erstellen
    // Kriterium: Die Beschreibung darf maximal 1024 Zeichen lang sein.
    @Test
    void descriptionWith1025CharactersIsInvalid() {
        Task task = validTask();
        task.setDescription("b".repeat(1025));

        assertEquals(
                List.of(TaskValidator.DESCRIPTION_TOO_LONG), validator.validateForCreate(task));
    }

    @Test
    void missingPriorityIsInvalid() {
        Task task = validTask();
        task.setPriority(null);

        assertEquals(List.of(TaskValidator.PRIORITY_REQUIRED), validator.validateForCreate(task));
    }

    @Test
    void dueDateIsOptional() {
        Task task = validTask();
        task.setDueDate(null);

        assertTrue(validator.validateForCreate(task).isEmpty());
    }

    @Test
    void dueDateTodayIsValid() {
        Task task = validTask();
        task.setDueDate(TODAY);

        assertTrue(validator.validateForCreate(task).isEmpty());
    }

    // US 4 - Aufgabe erstellen
    // Kriterium: Das Fälligkeitsdatum darf nicht in der Vergangenheit liegen.
    @Test
    void dueDateYesterdayIsInvalid() {
        Task task = validTask();
        task.setDueDate(TODAY.minusDays(1));

        assertEquals(List.of(TaskValidator.DUE_DATE_IN_PAST), validator.validateForCreate(task));
    }

    @Test
    void reportsAllErrorsAtOnce() {
        Task task = validTask();
        task.setTitle("");
        task.setPriority(null);
        task.setDueDate(TODAY.minusDays(1));

        assertEquals(
                List.of(
                        TaskValidator.TITLE_REQUIRED,
                        TaskValidator.PRIORITY_REQUIRED,
                        TaskValidator.DUE_DATE_IN_PAST),
                validator.validateForCreate(task));
    }

    // US 5 - Aufgabe bearbeiten
    // Kriterium: Beim Bearbeiten gelten dieselben Validierungsregeln wie beim Erstellen.
    @Test
    void overdueTaskCanBeEditedIfDueDateIsUnchanged() {
        Task original = validTask();
        original.setDueDate(LocalDate.of(2026, 11, 15));

        Task edited = validTask();
        edited.setTitle("Bericht finalisieren");
        edited.setDueDate(LocalDate.of(2026, 11, 15));

        assertTrue(validator.validateForUpdate(edited, original).isEmpty());
    }

    @Test
    void changingDueDateToThePastIsInvalid() {
        Task original = validTask();
        original.setDueDate(LocalDate.of(2026, 11, 30));

        Task edited = validTask();
        edited.setDueDate(TODAY.minusDays(1));

        assertEquals(
                List.of(TaskValidator.DUE_DATE_IN_PAST),
                validator.validateForUpdate(edited, original));
    }

    @Test
    void editingStillValidatesOtherFields() {
        Task original = validTask();

        Task edited = validTask();
        edited.setTitle("a".repeat(201));

        assertEquals(
                List.of(TaskValidator.TITLE_TOO_LONG),
                validator.validateForUpdate(edited, original));
    }
}

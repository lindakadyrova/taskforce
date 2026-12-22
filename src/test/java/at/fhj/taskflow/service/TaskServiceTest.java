package at.fhj.taskflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import at.fhj.taskflow.model.Priority;
import at.fhj.taskflow.model.Status;
import at.fhj.taskflow.model.StatusChange;
import at.fhj.taskflow.model.Task;
import at.fhj.taskflow.persistence.StatusChangeRepository;
import at.fhj.taskflow.persistence.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Europe/Vienna");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 22, 10, 0);
    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 11, 20, 9, 0);
    private static final int USER_ID = 1;
    private static final int OTHER_USER_ID = 2;
    private static final int TASK_ID = 7;

    @Mock private TaskRepository taskRepository;
    @Mock private StatusChangeRepository statusChangeRepository;

    private TaskService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);
        service =
                new TaskService(
                        taskRepository, statusChangeRepository, new TaskValidator(clock), clock);
    }

    private static Task newTask(String title) {
        Task task = new Task();
        task.setTitle(title);
        task.setPriority(Priority.HIGH);
        return task;
    }

    private static Task storedTask(int userId, Status status) {
        Task task = newTask("Bericht schreiben");
        task.setId(TASK_ID);
        task.setUserId(userId);
        task.setStatus(status);
        task.setCreatedAt(CREATED);
        task.setUpdatedAt(CREATED);
        return task;
    }

    private void givenStored(Task task) {
        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));
    }

    @Test
    void constructorRejectsNull() {
        Clock clock = Clock.systemDefaultZone();
        assertThrows(
                NullPointerException.class,
                () ->
                        new TaskService(
                                null, statusChangeRepository, new TaskValidator(clock), clock));
    }

    // US 4 - Aufgabe erstellen
    // Kriterium: Eine neue Aufgabe erhält automatisch eine eindeutige ID, einen
    //            Erstellungszeitpunkt und den Status OFFEN.
    @Test
    void createTaskSetsDefaultsAndSaves() {
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task task = invocation.getArgument(0);
                    task.setId(42);
                    return task;
                });

        Task input = newTask("Bericht schreiben");
        input.setStatus(Status.DONE);
        input.setDeleted(true);

        Task created = service.createTask(USER_ID, input);

        assertEquals(42, created.getId());
        assertEquals(USER_ID, created.getUserId());
        assertEquals(Status.OPEN, created.getStatus());
        assertFalse(created.isDeleted());
        assertEquals(NOW, created.getCreatedAt());
        assertEquals(NOW, created.getUpdatedAt());
    }

    @Test
    void createTaskRecordsInitialStatusInHistory() {
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> {
                    Task task = invocation.getArgument(0);
                    task.setId(42);
                    return task;
                });

        service.createTask(USER_ID, newTask("Bericht schreiben"));

        ArgumentCaptor<StatusChange> captor = ArgumentCaptor.forClass(StatusChange.class);
        verify(statusChangeRepository).save(captor.capture());
        StatusChange change = captor.getValue();
        assertEquals(42, change.getTaskId());
        assertNull(change.getOldStatus());
        assertEquals(Status.OPEN, change.getNewStatus());
        assertEquals(NOW, change.getChangedAt());
    }

    @Test
    void createInvalidTaskThrowsAndSavesNothing() {
        ValidationException exception =
                assertThrows(
                        ValidationException.class, () -> service.createTask(USER_ID, newTask("")));

        assertEquals(List.of(TaskValidator.TITLE_REQUIRED), exception.getErrors());
        verifyNoInteractions(taskRepository, statusChangeRepository);
    }

    @Test
    void updateTaskChangesOnlyEditableFields() {
        Task stored = storedTask(USER_ID, Status.IN_PROGRESS);
        givenStored(stored);
        when(taskRepository.save(any(Task.class))).thenAnswer(returnsFirstArg());

        Task changes = newTask("Bericht finalisieren");
        changes.setId(TASK_ID);
        changes.setDescription("Q4");
        changes.setPriority(Priority.MEDIUM);
        changes.setDueDate(LocalDate.of(2026, 11, 30));
        changes.setStatus(Status.DONE);
        changes.setUserId(OTHER_USER_ID);

        Task updated = service.updateTask(USER_ID, changes);

        assertEquals("Bericht finalisieren", updated.getTitle());
        assertEquals("Q4", updated.getDescription());
        assertEquals(Priority.MEDIUM, updated.getPriority());
        assertEquals(LocalDate.of(2026, 11, 30), updated.getDueDate());
        assertEquals(NOW, updated.getUpdatedAt());

        assertEquals(TASK_ID, updated.getId());
        assertEquals(USER_ID, updated.getUserId());
        assertEquals(Status.IN_PROGRESS, updated.getStatus());
        assertEquals(CREATED, updated.getCreatedAt());
    }

    // US 1 - Anmelden
    // Kriterium: Jeder Benutzer sieht und bearbeitet nur seine eigenen Aufgaben.
    @Test
    void updateTaskOfOtherUserThrowsNotFound() {
        givenStored(storedTask(OTHER_USER_ID, Status.OPEN));

        Task changes = newTask("Gehackt");
        changes.setId(TASK_ID);

        assertThrows(TaskNotFoundException.class, () -> service.updateTask(USER_ID, changes));
        verify(taskRepository, never()).save(any());
    }

    @Test
    void updateNonExistingTaskThrowsNotFound() {
        when(taskRepository.findById(99)).thenReturn(Optional.empty());

        Task changes = newTask("Egal");
        changes.setId(99);

        assertThrows(TaskNotFoundException.class, () -> service.updateTask(USER_ID, changes));
    }

    @Test
    void updateDeletedTaskThrowsNotFound() {
        Task stored = storedTask(USER_ID, Status.OPEN);
        stored.setDeleted(true);
        givenStored(stored);

        Task changes = newTask("Egal");
        changes.setId(TASK_ID);

        assertThrows(TaskNotFoundException.class, () -> service.updateTask(USER_ID, changes));
    }

    @Test
    void updateWithInvalidDataThrowsAndSavesNothing() {
        givenStored(storedTask(USER_ID, Status.OPEN));

        Task changes = newTask("a".repeat(201));
        changes.setId(TASK_ID);

        ValidationException exception =
                assertThrows(ValidationException.class, () -> service.updateTask(USER_ID, changes));

        assertEquals(List.of(TaskValidator.TITLE_TOO_LONG), exception.getErrors());
        verify(taskRepository, never()).save(any());
    }

    // US 7 - Aufgabe löschen
    // Kriterium: Gelöschte Aufgaben werden nur als gelöscht markiert und bleiben in der Datenbank.
    @Test
    void deleteTaskMarksTaskAsDeleted() {
        Task stored = storedTask(USER_ID, Status.OPEN);
        givenStored(stored);

        service.deleteTask(USER_ID, TASK_ID);

        verify(taskRepository).save(stored);
        assertTrue(stored.isDeleted());
        assertEquals(NOW, stored.getUpdatedAt());
        verifyNoInteractions(statusChangeRepository);
    }

    @Test
    void deleteAlreadyDeletedTaskThrowsNotFound() {
        Task stored = storedTask(USER_ID, Status.OPEN);
        stored.setDeleted(true);
        givenStored(stored);

        assertThrows(TaskNotFoundException.class, () -> service.deleteTask(USER_ID, TASK_ID));
        verify(taskRepository, never()).save(any());
    }

    @Test
    void deleteTaskOfOtherUserThrowsNotFound() {
        givenStored(storedTask(OTHER_USER_ID, Status.OPEN));

        assertThrows(TaskNotFoundException.class, () -> service.deleteTask(USER_ID, TASK_ID));
    }

    // US 6 - Status einer Aufgabe ändern
    // Kriterium: Jede Statusänderung wird mit Zeitstempel gespeichert.
    @Test
    void changeStatusSavesNewStatusAndHistoryEntry() {
        Task stored = storedTask(USER_ID, Status.OPEN);
        givenStored(stored);
        when(taskRepository.save(any(Task.class))).thenAnswer(returnsFirstArg());

        Task result = service.changeStatus(USER_ID, TASK_ID, Status.DONE);

        assertEquals(Status.DONE, result.getStatus());
        assertEquals(NOW, result.getUpdatedAt());

        ArgumentCaptor<StatusChange> captor = ArgumentCaptor.forClass(StatusChange.class);
        verify(statusChangeRepository).save(captor.capture());
        StatusChange change = captor.getValue();
        assertEquals(TASK_ID, change.getTaskId());
        assertEquals(Status.OPEN, change.getOldStatus());
        assertEquals(Status.DONE, change.getNewStatus());
        assertEquals(NOW, change.getChangedAt());
    }

    @Test
    void doneTaskCanBeReopened() {
        givenStored(storedTask(USER_ID, Status.DONE));
        when(taskRepository.save(any(Task.class))).thenAnswer(returnsFirstArg());

        Task result = service.changeStatus(USER_ID, TASK_ID, Status.OPEN);

        assertEquals(Status.OPEN, result.getStatus());
    }

    @Test
    void changeStatusToSameStatusDoesNothing() {
        Task stored = storedTask(USER_ID, Status.OPEN);
        givenStored(stored);

        Task result = service.changeStatus(USER_ID, TASK_ID, Status.OPEN);

        assertSame(stored, result);
        assertEquals(CREATED, stored.getUpdatedAt());
        verify(taskRepository, never()).save(any());
        verifyNoInteractions(statusChangeRepository);
    }

    @Test
    void changeStatusOfOtherUsersTaskThrowsNotFound() {
        givenStored(storedTask(OTHER_USER_ID, Status.OPEN));

        assertThrows(
                TaskNotFoundException.class,
                () -> service.changeStatus(USER_ID, TASK_ID, Status.DONE));
        verifyNoInteractions(statusChangeRepository);
    }

    @Test
    void changeStatusRejectsNull() {
        assertThrows(
                NullPointerException.class, () -> service.changeStatus(USER_ID, TASK_ID, null));
    }

    @Test
    void statusHistoryIsSortedOldestFirst() {
        givenStored(storedTask(USER_ID, Status.DONE));
        StatusChange earlier =
                new StatusChange(
                        1,
                        TASK_ID,
                        Status.OPEN,
                        Status.IN_PROGRESS,
                        LocalDateTime.of(2026, 11, 20, 9, 0));
        StatusChange later =
                new StatusChange(
                        2,
                        TASK_ID,
                        Status.IN_PROGRESS,
                        Status.DONE,
                        LocalDateTime.of(2026, 11, 21, 16, 30));
        when(statusChangeRepository.findByTaskId(TASK_ID)).thenReturn(List.of(later, earlier));

        assertEquals(List.of(earlier, later), service.getStatusHistory(USER_ID, TASK_ID));
    }

    @Test
    void statusHistoryOfOtherUsersTaskThrowsNotFound() {
        givenStored(storedTask(OTHER_USER_ID, Status.OPEN));

        assertThrows(TaskNotFoundException.class, () -> service.getStatusHistory(USER_ID, TASK_ID));
        verifyNoInteractions(statusChangeRepository);
    }

    // --- Liste ---

    @Test
    void getTasksReturnsActiveTasksOfUser() {
        List<Task> tasks = List.of(storedTask(USER_ID, Status.OPEN));
        when(taskRepository.findActiveByUserId(USER_ID)).thenReturn(tasks);

        assertEquals(tasks, service.getTasks(USER_ID));
    }
}

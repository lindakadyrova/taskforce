package at.fhj.taskflow.service;

import at.fhj.taskflow.model.Task;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TaskValidator {

    public static final int MAX_TITLE_LENGTH = 200;
    public static final int MAX_DESCRIPTION_LENGTH = 1024;

    public static final String TITLE_REQUIRED = "Titel ist ein Pflichtfeld";
    public static final String TITLE_TOO_LONG = "Titel darf maximal 200 Zeichen lang sein";
    public static final String DESCRIPTION_TOO_LONG =
            "Beschreibung darf maximal 1024 Zeichen lang sein";
    public static final String PRIORITY_REQUIRED = "Priorität ist ein Pflichtfeld";
    public static final String DUE_DATE_IN_PAST =
            "Fälligkeitsdatum darf nicht in der Vergangenheit liegen";

    private final Clock clock;

    public TaskValidator(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public List<String> validateForCreate(Task task) {
        List<String> errors = validateFields(task);
        validateDueDate(task.getDueDate(), errors);
        return errors;
    }

    public List<String> validateForUpdate(Task task, Task original) {
        List<String> errors = validateFields(task);
        if (!Objects.equals(task.getDueDate(), original.getDueDate())) {
            validateDueDate(task.getDueDate(), errors);
        }
        return errors;
    }

    private List<String> validateFields(Task task) {
        List<String> errors = new ArrayList<>();

        String title = task.getTitle();
        if (title == null || title.isBlank()) {
            errors.add(TITLE_REQUIRED);
        } else if (title.length() > MAX_TITLE_LENGTH) {
            errors.add(TITLE_TOO_LONG);
        }

        String description = task.getDescription();
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            errors.add(DESCRIPTION_TOO_LONG);
        }

        if (task.getPriority() == null) {
            errors.add(PRIORITY_REQUIRED);
        }

        return errors;
    }

    private void validateDueDate(LocalDate dueDate, List<String> errors) {
        if (dueDate != null && dueDate.isBefore(LocalDate.now(clock))) {
            errors.add(DUE_DATE_IN_PAST);
        }
    }
}

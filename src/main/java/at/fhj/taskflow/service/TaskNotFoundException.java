package at.fhj.taskflow.service;

public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(int taskId) {
        super("Aufgabe " + taskId + " wurde nicht gefunden");
    }
}

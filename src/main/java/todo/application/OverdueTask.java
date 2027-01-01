package todo.application;

import todo.domain.Task;

public record OverdueTask(Task task, String listName) {}

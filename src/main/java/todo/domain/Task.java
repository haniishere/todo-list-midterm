package todo.domain;

public record Task(long id, long listId, TaskDetails details, boolean completed) {
    public Task edit(TaskDetails replacement) {
        if (completed) throw new RuleViolation("Completed tasks cannot be edited.");
        return new Task(id, listId, replacement, false);
    }
    public Task changeStatus(boolean target) {
        if (target == completed) throw new RuleViolation("Task already has the requested status.");
        return new Task(id, listId, details, target);
    }
}

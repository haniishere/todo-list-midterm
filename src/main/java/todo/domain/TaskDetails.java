package todo.domain;

import java.time.*;

public record TaskDetails(String title, Priority priority, LocalDate dueDate) {
    public TaskDetails {
        if (title == null) throw new RuleViolation("Task title is required.");
        title = title.strip();
        int size = title.codePointCount(0, title.length());
        if (size < 1 || size > 80) throw new RuleViolation("Task title must have 1-80 characters.");
        if (priority == null) throw new RuleViolation("Priority must be LOW, MEDIUM or HIGH.");
    }
    public void validateDeadline(Clock clock) {
        if (dueDate != null && dueDate.isBefore(LocalDate.now(clock)))
            throw new RuleViolation("Deadline must be today or later.");
    }
}

package todo.application;

import todo.application.repository.*;
import todo.domain.*;
import java.time.*;
import java.util.*;

public final class TaskService implements TaskOperations {
    private final ListRepository lists;
    private final TaskRepository tasks;
    private final Session session;
    private final Clock clock;
    private final OwnedRecords owned;
    public TaskService(ListRepository lists, TaskRepository tasks, Session session, Clock clock) {
        this.lists = lists; this.tasks = tasks; this.session = session; this.clock = clock;
        this.owned = new OwnedRecords(session, lists, tasks);
    }
    public Task addTask(long id, String title, Priority priority, LocalDate due) {
        owned.list(id);
        TaskDetails details = new TaskDetails(title, priority, due);
        details.validateDeadline(clock);
        return tasks.create(id, details);
    }
    public List<Task> viewTasks(long id) { owned.list(id); return tasks.findByList(id); }
    public Task editTask(long id, String title, Priority priority, LocalDate due, boolean changeDue) {
        Task task = owned.task(id);
        if (task.completed()) throw new RuleViolation("Completed tasks cannot be edited.");
        TaskDetails old = task.details();
        TaskDetails next = new TaskDetails(title == null ? old.title() : title,
                priority == null ? old.priority() : priority, changeDue ? due : old.dueDate());
        if (changeDue) next.validateDeadline(clock);
        return tasks.replace(task.edit(next));
    }
    public Task changeStatus(long id, boolean completed) {
        return tasks.replace(owned.task(id).changeStatus(completed));
    }
    public boolean deleteTask(long id, boolean confirmed) {
        owned.task(id);
        if (!confirmed) return false;
        tasks.delete(id);
        return true;
    }
    public List<OverdueTask> viewOverdue() {
        long owner = session.requireUser();
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(owner).stream().flatMap(l -> tasks.findByList(l.id()).stream()
                .filter(t -> !t.completed() && t.details().dueDate() != null &&
                        t.details().dueDate().isBefore(today))
                .map(t -> new OverdueTask(t, l.name().value())))
                .sorted(Comparator.comparing((OverdueTask o) -> o.task().details().dueDate())
                        .thenComparingLong(o -> o.task().id())).toList();
    }
}

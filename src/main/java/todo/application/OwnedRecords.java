package todo.application;

import todo.application.repository.*;
import todo.domain.*;

final class OwnedRecords {
    private final Session session;
    private final ListRepository lists;
    private final TaskRepository tasks;
    OwnedRecords(Session session, ListRepository lists, TaskRepository tasks) {
        this.session = session; this.lists = lists; this.tasks = tasks;
    }
    private RuleViolation notFound() { return new RuleViolation("مورد یافت نشد"); }
    TodoList list(long id) {
        long owner = session.requireUser();
        return lists.findById(id).filter(l -> l.ownerId() == owner).orElseThrow(this::notFound);
    }
    Task task(long id) {
        session.requireUser();
        Task task = tasks.findById(id).orElseThrow(this::notFound);
        list(task.listId());
        return task;
    }
}

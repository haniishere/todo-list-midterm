package todo.application;

import todo.domain.*;
import todo.infra.MemoryStore;
import java.time.*;
import java.util.*;

public final class InitialService implements AccountOperations, ListOperations, TaskOperations {
    private final MemoryStore store;
    private final Session session;
    private final Clock clock;
    public InitialService(MemoryStore store, Session session, Clock clock) {
        this.store = store;
        this.session = session;
        this.clock = clock;
    }
    public void register(String name, String password) {
        session.requireGuest();
        Username username = new Username(name);
        if (store.findUser(username).isPresent()) throw new RuleViolation("Username already exists.");
        store.createUser(username, PasswordHash.create(password));
    }
    public void login(String name, String password) {
        session.requireGuest();
        if (name == null || name.isBlank()) throw new RuleViolation("Incorrect username or password.");
        User user = store.findUser(new Username(name))
                .filter(u -> u.passwordHash().matches(password))
                .orElseThrow(() -> new RuleViolation("Incorrect username or password."));
        session.signIn(user.id());
    }
    public void logout() { session.signOut(); }
    public boolean isSignedIn() { return session.isSignedIn(); }
    private RuleViolation notFound() { return new RuleViolation("مورد یافت نشد"); }
    private TodoList ownedList(long id) {
        long owner = session.requireUser();
        return store.findList(id).filter(l -> l.ownerId() == owner).orElseThrow(this::notFound);
    }
    private Task ownedTask(long id) {
        session.requireUser();
        Task task = store.findTask(id).orElseThrow(this::notFound);
        ownedList(task.listId());
        return task;
    }
    public TodoList createList(String name) {
        long owner = session.requireUser();
        ListName validName = new ListName(name);
        if (store.listsOf(owner).stream().anyMatch(l -> l.name().equals(validName)))
            throw new RuleViolation("List name already exists.");
        return store.createList(owner, validName);
    }
    public List<ListSummary> viewLists() {
        long owner = session.requireUser();
        return store.listsOf(owner).stream().map(l -> new ListSummary(l.id(), l.name().value(),
                store.tasksOf(l.id()).stream().filter(t -> !t.completed()).count())).toList();
    }
    public void deleteList(long id) {
        ownedList(id);
        if (!store.tasksOf(id).isEmpty()) throw new RuleViolation("Only empty lists can be deleted.");
        store.deleteList(id);
    }
    public Task addTask(long id, String title, Priority priority, LocalDate due) {
        ownedList(id);
        TaskDetails details = new TaskDetails(title, priority, due);
        details.validateDeadline(clock);
        return store.createTask(id, details);
    }
    public List<Task> viewTasks(long id) { ownedList(id); return store.tasksOf(id); }
    public Task editTask(long id, String title, Priority priority, LocalDate due, boolean changeDue) {
        Task task = ownedTask(id);
        if (task.completed()) throw new RuleViolation("Completed tasks cannot be edited.");
        TaskDetails old = task.details();
        TaskDetails next = new TaskDetails(title == null ? old.title() : title,
                priority == null ? old.priority() : priority, changeDue ? due : old.dueDate());
        if (changeDue) next.validateDeadline(clock);
        return store.replaceTask(task.edit(next));
    }
    public Task changeStatus(long id, boolean completed) {
        return store.replaceTask(ownedTask(id).changeStatus(completed));
    }
    public boolean deleteTask(long id, boolean confirmed) {
        ownedTask(id);
        if (!confirmed) return false;
        store.deleteTask(id);
        return true;
    }
    public List<OverdueTask> viewOverdue() {
        long owner = session.requireUser();
        LocalDate today = LocalDate.now(clock);
        return store.listsOf(owner).stream().flatMap(l -> store.tasksOf(l.id()).stream()
                .filter(t -> !t.completed() && t.details().dueDate() != null &&
                        t.details().dueDate().isBefore(today))
                .map(t -> new OverdueTask(t, l.name().value())))
                .sorted(Comparator.comparing((OverdueTask o) -> o.task().details().dueDate())
                        .thenComparingLong(o -> o.task().id())).toList();
    }
}

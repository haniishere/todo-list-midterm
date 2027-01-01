package todo.application;

import todo.application.repository.*;
import todo.domain.*;
import java.util.List;

public final class ListService implements ListOperations {
    private final ListRepository lists;
    private final TaskRepository tasks;
    private final Session session;
    private final OwnedRecords owned;
    public ListService(ListRepository lists, TaskRepository tasks, Session session) {
        this.lists = lists; this.tasks = tasks; this.session = session;
        this.owned = new OwnedRecords(session, lists, tasks);
    }
    public TodoList createList(String name) {
        long owner = session.requireUser();
        ListName validName = new ListName(name);
        if (lists.findByOwner(owner).stream().anyMatch(l -> l.name().equals(validName)))
            throw new RuleViolation("List name already exists.");
        return lists.create(owner, validName);
    }
    public List<ListSummary> viewLists() {
        long owner = session.requireUser();
        return lists.findByOwner(owner).stream().map(l -> new ListSummary(l.id(), l.name().value(),
                tasks.findByList(l.id()).stream().filter(t -> !t.completed()).count())).toList();
    }
    public void deleteList(long id) {
        owned.list(id);
        if (!tasks.findByList(id).isEmpty()) throw new RuleViolation("Only empty lists can be deleted.");
        lists.delete(id);
    }
}

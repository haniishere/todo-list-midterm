package todo.infra;

import todo.application.repository.*;
import todo.domain.*;
import java.util.*;

public final class InMemoryListRepository implements ListRepository {
    private final Map<Long, TodoList> lists = new LinkedHashMap<>();
    private long nextId = 1;
    public Optional<TodoList> findById(long id) { return Optional.ofNullable(lists.get(id)); }
    public List<TodoList> findByOwner(long ownerId) {
        return lists.values().stream().filter(l -> l.ownerId() == ownerId).toList();
    }
    public TodoList create(long ownerId, ListName name) {
        if (findByOwner(ownerId).stream().anyMatch(l -> l.name().equals(name)))
            throw new DataAccessException("Duplicate list name.");
        TodoList list = new TodoList(nextId, ownerId, name);
        lists.put(list.id(), list);
        nextId++;
        return list;
    }
    public void delete(long id) {
        if (!lists.containsKey(id)) throw new DataAccessException("Cannot delete absent list.");
        lists.remove(id);
    }
}

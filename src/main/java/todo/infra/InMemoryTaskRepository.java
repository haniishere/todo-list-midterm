package todo.infra;

import todo.application.repository.*;
import todo.domain.*;
import java.util.*;

public final class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextId = 1;
    public Optional<Task> findById(long id) { return Optional.ofNullable(tasks.get(id)); }
    public List<Task> findByList(long listId) {
        return tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }
    public Task create(long listId, TaskDetails details) {
        Task task = new Task(nextId, listId, details, false);
        tasks.put(task.id(), task);
        nextId++;
        return task;
    }
    public Task replace(Task task) {
        Task existing = tasks.get(task.id());
        if (existing == null || existing.listId() != task.listId())
            throw new DataAccessException("Cannot replace absent task or change its list.");
        tasks.put(task.id(), task);
        return task;
    }
    public void delete(long id) {
        if (!tasks.containsKey(id)) throw new DataAccessException("Cannot delete absent task.");
        tasks.remove(id);
    }
}

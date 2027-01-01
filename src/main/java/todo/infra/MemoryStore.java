package todo.infra;

import todo.domain.*;
import java.util.*;

public final class MemoryStore {
    private final Map<Long, User> users = new LinkedHashMap<>();
    private final Map<Long, TodoList> lists = new LinkedHashMap<>();
    private final Map<Long, Task> tasks = new LinkedHashMap<>();
    private long nextUser = 1, nextList = 1, nextTask = 1;

    public Optional<User> findUser(Username username) {
        return users.values().stream().filter(u -> u.username().equals(username)).findFirst();
    }
    public User createUser(Username username, PasswordHash hash) {
        User user = new User(nextUser++, username, hash);
        users.put(user.id(), user);
        return user;
    }
    public Optional<TodoList> findList(long id) { return Optional.ofNullable(lists.get(id)); }
    public List<TodoList> listsOf(long owner) {
        return lists.values().stream().filter(l -> l.ownerId() == owner).toList();
    }
    public TodoList createList(long owner, ListName name) {
        TodoList list = new TodoList(nextList++, owner, name);
        lists.put(list.id(), list);
        return list;
    }
    public void deleteList(long id) { lists.remove(id); }
    public Optional<Task> findTask(long id) { return Optional.ofNullable(tasks.get(id)); }
    public List<Task> tasksOf(long listId) {
        return tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }
    public Task createTask(long listId, TaskDetails details) {
        Task task = new Task(nextTask++, listId, details, false);
        tasks.put(task.id(), task);
        return task;
    }
    public Task replaceTask(Task task) { tasks.put(task.id(), task); return task; }
    public void deleteTask(long id) { tasks.remove(id); }
}

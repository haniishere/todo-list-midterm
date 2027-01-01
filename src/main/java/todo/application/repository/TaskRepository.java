package todo.application.repository;

import todo.domain.*;
import java.util.*;

public interface TaskRepository {
    /** Empty means no matching ID; access failures throw DataAccessException. */
    Optional<Task> findById(long id);
    /** Empty list means no tasks for this list; failures throw DataAccessException. */
    List<Task> findByList(long listId);
    /** Allocate a globally unique task ID and insert incomplete task. */
    Task create(long listId, TaskDetails details);
    /** Atomically replace an existing task with same ID/list ID; returns stored replacement. */
    Task replace(Task task);
    /** Delete existing task; caller has verified ownership and confirmation. */
    void delete(long id);
}

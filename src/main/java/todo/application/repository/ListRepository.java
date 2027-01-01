package todo.application.repository;

import todo.domain.*;
import java.util.*;

public interface ListRepository {
    /** Empty means no list with this ID; access failures throw DataAccessException. */
    Optional<TodoList> findById(long id);
    /** Empty list means owner has no lists; failures throw DataAccessException. */
    List<TodoList> findByOwner(long ownerId);
    /** Allocate a unique ID and store a list; owner/name must be unique. */
    TodoList create(long ownerId, ListName name);
    /** Delete an existing list; caller has verified ownership and that it has no tasks. */
    void delete(long id);
}

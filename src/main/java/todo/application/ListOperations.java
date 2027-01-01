package todo.application;

import todo.domain.TodoList;
import java.util.List;

public interface ListOperations {
    TodoList createList(String name);
    List<ListSummary> viewLists();
    void deleteList(long listId);
}

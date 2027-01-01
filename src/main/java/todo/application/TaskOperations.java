package todo.application;

import todo.domain.*;
import java.time.LocalDate;
import java.util.List;

public interface TaskOperations {
    Task addTask(long listId, String title, Priority priority, LocalDate deadline);
    List<Task> viewTasks(long listId);
    Task editTask(long taskId, String title, Priority priority, LocalDate deadline, boolean changeDeadline);
    Task changeStatus(long taskId, boolean completed);
    boolean deleteTask(long taskId, boolean confirmed);
    List<OverdueTask> viewOverdue();
}

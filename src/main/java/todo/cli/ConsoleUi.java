package todo.cli;

import todo.application.*;
import todo.domain.*;
import todo.application.repository.DataAccessException;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public final class ConsoleUi {
    private final AppServices app;
    private final Scanner in;
    private final PrintWriter out;
    public ConsoleUi(AppServices app, Reader input, PrintWriter output) {
        this.app = app;
        in = new Scanner(input);
        out = output;
    }
    private String ask(String prompt) {
        out.print(prompt + ": "); out.flush();
        if (!in.hasNextLine()) throw new NoSuchElementException();
        return in.nextLine();
    }
    private long id(String prompt) {
        try { return Long.parseLong(ask(prompt).strip()); }
        catch (NumberFormatException e) { throw new RuleViolation("Invalid ID."); }
    }
    private Priority priority(String s) {
        try { return Priority.valueOf(s.strip().toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException e) { throw new RuleViolation("Priority must be LOW, MEDIUM or HIGH."); }
    }
    private LocalDate date(String s) {
        if (s.isBlank() || s.strip().equals("-")) return null;
        try {
            String v = s.strip();
            if (!v.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw new DateTimeParseException("format", v, 0);
            return LocalDate.parse(v);
        } catch (DateTimeParseException e) { throw new RuleViolation("Invalid Gregorian date (YYYY-MM-DD)."); }
    }
    private void task(Task t, String listName) {
        TaskDetails d = t.details();
        out.printf("%d | %s | %s | %s | %s%s%n", t.id(), d.title(), d.priority(),
                d.dueDate() == null ? "بدون مهلت" : d.dueDate(),
                t.completed() ? "DONE" : "TODO", listName == null ? "" : " | " + listName);
    }
    public void run() {
        out.println("To Do List — data lasts until exit.");
        while (true) {
            out.println(app.accounts().isSignedIn() ? "[Signed in]" : "[Guest]");
            out.println("1 Register | 2 Login | 3 Logout | 4 Create list | 5 View lists | 6 Delete list");
            out.println("7 Add task | 8 View tasks | 9 Edit task | 10 Change status | 11 Delete task | 12 Overdue | 0 Exit");
            try {
                String choice = ask("Choice").strip();
                if (choice.equals("0")) return;
                if (Set.of("4","5","6","7","8","9","10","11","12").contains(choice)
                        && !app.accounts().isSignedIn()) throw new RuleViolation("Login required.");
                switch (choice) {
                    case "1" -> { app.accounts().register(ask("Username"), ask("Password")); out.println("Registered."); }
                    case "2" -> { app.accounts().login(ask("Username"), ask("Password")); out.println("Logged in."); }
                    case "3" -> { app.accounts().logout(); out.println("Logged out."); }
                    case "4" -> out.println("List created: " + app.lists().createList(ask("List name")).id());
                    case "5" -> {
                        var rows = app.lists().viewLists();
                        if (rows.isEmpty()) out.println("No lists.");
                        else for (var row : rows) out.printf("%d | %s | remaining: %d%n", row.id(), row.name(), row.remaining());
                    }
                    case "6" -> { app.lists().deleteList(id("List ID")); out.println("List deleted."); }
                    case "7" -> {
                        Task t = app.tasks().addTask(id("List ID"), ask("Title"),
                                priority(ask("Priority (LOW/MEDIUM/HIGH)")), date(ask("Deadline YYYY-MM-DD (blank = none)")));
                        out.println("Task created: " + t.id());
                    }
                    case "8" -> {
                        var rows = app.tasks().viewTasks(id("List ID"));
                        if (rows.isEmpty()) out.println("No tasks.");
                        else for (var t : rows) task(t, null);
                    }
                    case "9" -> {
                        long id = id("Task ID");
                        String title = ask("New title (blank = keep)");
                        String p = ask("New priority (blank = keep)");
                        String deadline = ask("New deadline (blank = keep, - = remove)");
                        app.tasks().editTask(id, title.isEmpty() ? null : title, p.isEmpty() ? null : priority(p),
                                date(deadline), !deadline.isEmpty());
                        out.println("Task updated.");
                    }
                    case "10" -> {
                        long id = id("Task ID");
                        String state = ask("Target status (DONE/TODO)").strip().toUpperCase(Locale.ROOT);
                        if (!state.equals("DONE") && !state.equals("TODO")) throw new RuleViolation("Invalid status.");
                        app.tasks().changeStatus(id, state.equals("DONE")); out.println("Status updated.");
                    }
                    case "11" -> {
                        long id = id("Task ID");
                        String answer = ask("Confirm deletion (yes/no)").strip();
                        if (!answer.equalsIgnoreCase("yes") && !answer.equalsIgnoreCase("no"))
                            throw new RuleViolation("Answer yes or no.");
                        out.println(app.tasks().deleteTask(id, answer.equalsIgnoreCase("yes")) ? "Task deleted." : "Deletion cancelled.");
                    }
                    case "12" -> {
                        var rows = app.tasks().viewOverdue();
                        if (rows.isEmpty()) out.println("No overdue tasks.");
                        else for (var o : rows) task(o.task(), o.listName());
                    }
                    default -> out.println("Invalid choice.");
                }
            } catch (RuleViolation e) { out.println(e.getMessage()); }
              catch (DataAccessException e) { out.println("Data access error. Operation not completed."); }
              catch (NoSuchElementException e) { return; }
        }
    }
}

package todo;

import todo.application.*;
import todo.cli.ConsoleUi;
import todo.infra.*;
import todo.application.repository.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

public final class Main {
    public static AppServices create(Clock clock) {
        Session session = new Session();
        UserRepository users = new InMemoryUserRepository();
        ListRepository lists = new InMemoryListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();
        return new AppServices(new AccountService(users, session), new ListService(lists, tasks, session),
                new TaskService(lists, tasks, session, clock));
    }
    public static void main(String[] args) {
        new ConsoleUi(create(Clock.systemDefaultZone()), 
            new InputStreamReader(System.in, StandardCharsets.UTF_8),
            new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true)).run();
    }
}

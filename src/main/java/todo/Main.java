package todo;

import todo.application.*;
import todo.cli.ConsoleUi;
import todo.infra.MemoryStore;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

public final class Main {
    public static AppServices create(Clock clock) {
        InitialService service = new InitialService(new MemoryStore(), new Session(), clock);
        return new AppServices(service, service, service);
    }
    public static void main(String[] args) {
        new ConsoleUi(create(Clock.systemDefaultZone()), 
            new InputStreamReader(System.in, StandardCharsets.UTF_8),
            new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true)).run();
    }
}

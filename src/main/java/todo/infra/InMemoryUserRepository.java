package todo.infra;

import todo.application.repository.*;
import todo.domain.*;
import java.util.*;

public final class InMemoryUserRepository implements UserRepository {
    private final Map<Long, User> users = new LinkedHashMap<>();
    private long nextId = 1;
    public Optional<User> findByUsername(Username username) {
        return users.values().stream().filter(u -> u.username().equals(username)).findFirst();
    }
    public User create(Username username, PasswordHash hash) {
        if (findByUsername(username).isPresent()) throw new DataAccessException("Duplicate username.");
        User user = new User(nextId, username, hash);
        users.put(user.id(), user);
        nextId++;
        return user;
    }
}

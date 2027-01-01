package todo.application;

import todo.application.repository.UserRepository;
import todo.domain.*;

public final class AccountService implements AccountOperations {
    private final UserRepository users;
    private final Session session;
    public AccountService(UserRepository users, Session session) {
        this.users = users; this.session = session;
    }
    public void register(String name, String password) {
        session.requireGuest();
        Username username = new Username(name);
        if (users.findByUsername(username).isPresent()) throw new RuleViolation("Username already exists.");
        users.create(username, PasswordHash.create(password));
    }
    public void login(String name, String password) {
        session.requireGuest();
        if (name == null || name.isBlank()) throw new RuleViolation("Incorrect username or password.");
        User user = users.findByUsername(new Username(name))
                .filter(u -> u.passwordHash().matches(password))
                .orElseThrow(() -> new RuleViolation("Incorrect username or password."));
        session.signIn(user.id());
    }
    public void logout() { session.signOut(); }
    public boolean isSignedIn() { return session.isSignedIn(); }
}

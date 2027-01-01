package todo.application;

import todo.domain.RuleViolation;

public final class Session {
    private Long userId;
    public boolean isSignedIn() { return userId != null; }
    public void requireGuest() {
        if (isSignedIn()) throw new RuleViolation("Sign out first.");
    }
    public long requireUser() {
        if (userId == null) throw new RuleViolation("Login required.");
        return userId;
    }
    public void signIn(long id) { userId = id; }
    public void signOut() { requireUser(); userId = null; }
}

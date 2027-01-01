package todo.domain;

public final class RuleViolation extends RuntimeException {
    public RuleViolation(String message) { super(message); }
}

package todo.domain;

public record Username(String value) {
    public Username {
        if (value == null || (value = value.strip()).isEmpty())
            throw new RuleViolation("Username is required.");
    }
}

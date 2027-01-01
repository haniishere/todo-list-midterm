package todo.domain;

public record ListName(String value) {
    public ListName {
        if (value == null) throw new RuleViolation("List name is required.");
        value = value.strip();
        int size = value.codePointCount(0, value.length());
        if (size < 1 || size > 40) throw new RuleViolation("List name must have 1-40 characters.");
    }
}

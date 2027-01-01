package todo.domain;

public record User(long id, Username username, PasswordHash passwordHash) {}

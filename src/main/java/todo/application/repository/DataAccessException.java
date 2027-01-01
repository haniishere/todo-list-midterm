package todo.application.repository;

/** Storage operation failed; never use this to describe a normal empty search. */
public final class DataAccessException extends RuntimeException {
    public DataAccessException(String message) { super(message); }
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}

package todo.application;

public interface AccountOperations {
    void register(String username, String password);
    void login(String username, String password);
    void logout();
    boolean isSignedIn();
}

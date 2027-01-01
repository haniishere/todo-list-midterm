package todo.application.repository;

import todo.domain.*;
import java.util.Optional;

public interface UserRepository {
    /** Empty means no matching username; storage failures throw DataAccessException. */
    Optional<User> findByUsername(Username username);
    /** Create a unique account and allocate its ID; failure must not change stored data. */
    User create(Username username, PasswordHash hash);
}

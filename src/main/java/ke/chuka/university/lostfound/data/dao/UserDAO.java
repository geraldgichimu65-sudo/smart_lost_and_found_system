package ke.chuka.university.lostfound.data.dao;

import ke.chuka.university.lostfound.domain.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for User entity.
 */
public interface UserDAO {
    
    /**
     * Saves a new user to the database.
     */
    Long save(User user) throws SQLException;

    /**
     * Updates an existing user.
     */
    void update(User user) throws SQLException;

    /**
     * Finds a user by ID.
     */
    Optional<User> findById(Long id) throws SQLException;

    /**
     * Finds a user by email address.
     */
    Optional<User> findByEmail(String email) throws SQLException;

    /**
     * Retrieves all users.
     */
    List<User> findAll() throws SQLException;

    /**
     * Deletes a user by ID.
     */
    void delete(Long id) throws SQLException;

    /**
     * Checks if an email already exists.
     */
    boolean emailExists(String email) throws SQLException;
}

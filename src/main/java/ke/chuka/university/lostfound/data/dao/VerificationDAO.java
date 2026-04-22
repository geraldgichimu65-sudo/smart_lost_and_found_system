package ke.chuka.university.lostfound.data.dao;

import ke.chuka.university.lostfound.domain.Verification;
import ke.chuka.university.lostfound.domain.VerificationStatus;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Verification entities.
 * Provides CRUD operations and specialized queries for ownership verification management.
 * 
 * @author Senior Java Developer
 * @version 1.0
 */
public interface VerificationDAO {
    
    /**
     * Persists a new verification request to the database.
     *
     * @param verification the verification request to save
     * @return the saved verification with generated ID
     * @throws SQLException if database operation fails
     */
    Verification save(Verification verification) throws SQLException;
    
    /**
     * Updates an existing verification request.
     *
     * @param verification the verification to update
     * @throws SQLException if database operation fails
     */
    void update(Verification verification) throws SQLException;
    
    /**
     * Retrieves a verification by its unique identifier.
     *
     * @param id the verification ID
     * @return Optional containing the verification if found
     * @throws SQLException if database operation fails
     */
    Optional<Verification> findById(Long id) throws SQLException;
    
    /**
     * Retrieves all verifications with a specific status.
     *
     * @param status the verification status to filter by
     * @return list of verifications matching the status
     * @throws SQLException if database operation fails
     */
    List<Verification> findByStatus(VerificationStatus status) throws SQLException;
    
    /**
     * Retrieves all verification requests for a specific match.
     *
     * @param matchId the match identifier
     * @return list of verifications for the match
     * @throws SQLException if database operation fails
     */
    List<Verification> findByMatchId(Long matchId) throws SQLException;
    
    /**
     * Retrieves all verification requests submitted by a specific user.
     *
     * @param claimantId the user identifier
     * @return list of verifications submitted by the user
     * @throws SQLException if database operation fails
     */
    List<Verification> findByClaimantId(Long claimantId) throws SQLException;
    
    /**
     * Retrieves all verifications in the system.
     *
     * @return list of all verifications
     * @throws SQLException if database operation fails
     */
    List<Verification> findAll() throws SQLException;
    
    /**
     * Counts the number of pending verification requests.
     *
     * @return count of pending verifications
     * @throws SQLException if database operation fails
     */
    int countPending() throws SQLException;
    
    /**
     * Deletes a verification request.
     *
     * @param id the verification ID to delete
     * @throws SQLException if database operation fails
     */
    void delete(Long id) throws SQLException;
}

package ke.chuka.university.lostfound.data.dao;

import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.domain.Verification;
import ke.chuka.university.lostfound.domain.VerificationStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of VerificationDAO using JDBC.
 * Handles all database operations for verification requests with proper
 * transaction management and error handling.
 * 
 * @author Senior Java Developer
 * @version 1.0
 */
public class VerificationDAOImpl implements VerificationDAO {
    private static final Logger logger = LoggerFactory.getLogger(VerificationDAOImpl.class);
    
    private final DatabaseManager databaseManager;
    
    private static final String INSERT_SQL = 
        "INSERT INTO verifications (match_id, claimant_id, claimant_name, " +
        "submitted_serial_number, submitted_markings, verification_notes, status, submitted_at) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    
    private static final String UPDATE_SQL = 
        "UPDATE verifications SET status = ?, reviewed_by = ?, reviewer_name = ?, " +
        "review_notes = ?, reviewed_at = ? WHERE id = ?";
    
    private static final String FIND_BY_ID_SQL = 
        "SELECT * FROM verifications WHERE id = ?";
    
    private static final String FIND_BY_STATUS_SQL = 
        "SELECT * FROM verifications WHERE status = ? ORDER BY submitted_at DESC";
    
    private static final String FIND_BY_MATCH_ID_SQL = 
        "SELECT * FROM verifications WHERE match_id = ? ORDER BY submitted_at DESC";
    
    private static final String FIND_BY_CLAIMANT_ID_SQL = 
        "SELECT * FROM verifications WHERE claimant_id = ? ORDER BY submitted_at DESC";
    
    private static final String FIND_ALL_SQL = 
        "SELECT * FROM verifications ORDER BY submitted_at DESC";
    
    private static final String COUNT_PENDING_SQL = 
        "SELECT COUNT(*) FROM verifications WHERE status = 'PENDING'";
    
    private static final String DELETE_SQL = 
        "DELETE FROM verifications WHERE id = ?";
    
    public VerificationDAOImpl(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }
    
    @Override
    public Verification save(Verification verification) throws SQLException {
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, verification.getMatchId());
            stmt.setLong(2, verification.getClaimantId());
            stmt.setString(3, verification.getClaimantName());
            stmt.setString(4, verification.getSubmittedSerialNumber());
            stmt.setString(5, verification.getSubmittedMarkings());
            stmt.setString(6, verification.getVerificationNotes());
            stmt.setString(7, verification.getStatus().name());
            stmt.setObject(8, verification.getSubmittedAt());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating verification failed, no rows affected");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    verification.setId(generatedKeys.getLong(1));
                    logger.info("Verification created with ID: {}", verification.getId());
                } else {
                    throw new SQLException("Creating verification failed, no ID obtained");
                }
            }
            
            return verification;
        }
    }
    
    @Override
    public void update(Verification verification) throws SQLException {
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {
            
            stmt.setString(1, verification.getStatus().name());
            stmt.setObject(2, verification.getReviewedBy());
            stmt.setString(3, verification.getReviewerName());
            stmt.setString(4, verification.getReviewNotes());
            stmt.setObject(5, verification.getReviewedAt());
            stmt.setLong(6, verification.getId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Updating verification failed, no rows affected");
            }
            
            logger.info("Verification updated: {}", verification.getId());
        }
    }
    
    @Override
    public Optional<Verification> findById(Long id) throws SQLException {
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID_SQL)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToVerification(rs));
                }
            }
        }
        return Optional.empty();
    }
    
    @Override
    public List<Verification> findByStatus(VerificationStatus status) throws SQLException {
        List<Verification> verifications = new ArrayList<>();
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_STATUS_SQL)) {
            
            stmt.setString(1, status.name());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    verifications.add(mapResultSetToVerification(rs));
                }
            }
        }
        
        return verifications;
    }
    
    @Override
    public List<Verification> findByMatchId(Long matchId) throws SQLException {
        List<Verification> verifications = new ArrayList<>();
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_MATCH_ID_SQL)) {
            
            stmt.setLong(1, matchId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    verifications.add(mapResultSetToVerification(rs));
                }
            }
        }
        
        return verifications;
    }
    
    @Override
    public List<Verification> findByClaimantId(Long claimantId) throws SQLException {
        List<Verification> verifications = new ArrayList<>();
        
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_CLAIMANT_ID_SQL)) {
            
            stmt.setLong(1, claimantId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    verifications.add(mapResultSetToVerification(rs));
                }
            }
        }
        
        return verifications;
    }
    
    @Override
    public List<Verification> findAll() throws SQLException {
        List<Verification> verifications = new ArrayList<>();
        
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(FIND_ALL_SQL)) {
            
            while (rs.next()) {
                verifications.add(mapResultSetToVerification(rs));
            }
        }
        
        return verifications;
    }
    
    @Override
    public int countPending() throws SQLException {
        try (Connection conn = databaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(COUNT_PENDING_SQL)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    @Override
    public void delete(Long id) throws SQLException {
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {
            
            stmt.setLong(1, id);
            stmt.executeUpdate();
            
            logger.info("Verification deleted: {}", id);
        }
    }
    
    /**
     * Maps a ResultSet row to a Verification object.
     */
    private Verification mapResultSetToVerification(ResultSet rs) throws SQLException {
        Verification verification = new Verification();
        verification.setId(rs.getLong("id"));
        verification.setMatchId(rs.getLong("match_id"));
        verification.setClaimantId(rs.getLong("claimant_id"));
        verification.setClaimantName(rs.getString("claimant_name"));
        verification.setSubmittedSerialNumber(rs.getString("submitted_serial_number"));
        verification.setSubmittedMarkings(rs.getString("submitted_markings"));
        verification.setVerificationNotes(rs.getString("verification_notes"));
        verification.setStatus(VerificationStatus.valueOf(rs.getString("status")));
        
        // Handle nullable reviewed_by
        long reviewedByValue = rs.getLong("reviewed_by");
        if (!rs.wasNull()) {
            verification.setReviewedBy(reviewedByValue);
        }
        
        verification.setReviewerName(rs.getString("reviewer_name"));
        verification.setReviewNotes(rs.getString("review_notes"));
        
        // Handle submitted_at - SQLite stores as string
        String submittedAtStr = rs.getString("submitted_at");
        if (submittedAtStr != null) {
            verification.setSubmittedAt(LocalDateTime.parse(submittedAtStr.replace(" ", "T")));
        }
        
        // Handle reviewed_at - SQLite stores as string
        String reviewedAtStr = rs.getString("reviewed_at");
        if (reviewedAtStr != null) {
            verification.setReviewedAt(LocalDateTime.parse(reviewedAtStr.replace(" ", "T")));
        }
        
        return verification;
    }
}

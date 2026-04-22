package ke.chuka.university.lostfound.data.dao;

import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.domain.Match;
import ke.chuka.university.lostfound.domain.MatchStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of MatchDAO using JDBC.
 * 
 * @author Senior Java Developer
 * @version 1.0
 */
public class MatchDAOImpl implements MatchDAO {
    private static final Logger logger = LoggerFactory.getLogger(MatchDAOImpl.class);
    private final DatabaseManager dbManager;

    public MatchDAOImpl(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public Long save(Match match) throws SQLException {
        String sql = """
            INSERT INTO matches (lost_item_id, found_item_id, text_similarity_score, 
                               image_similarity_score, composite_similarity_score, 
                               serial_number_match, status, matched_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, match.getLostItemId());
            stmt.setLong(2, match.getFoundItemId());
            stmt.setDouble(3, match.getTextSimilarityScore());
            stmt.setDouble(4, match.getImageSimilarityScore());
            stmt.setDouble(5, match.getCompositeSimilarityScore());
            stmt.setBoolean(6, match.isSerialNumberMatch());
            stmt.setString(7, match.getStatus().name());
            stmt.setTimestamp(8, Timestamp.valueOf(match.getMatchedAt()));

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Long id = rs.getLong(1);
                    match.setId(id);
                    logger.info("Match saved with ID: {}", id);
                    return id;
                }
            }
        }
        return null;
    }
    
    @Override
    public void update(Match match) throws SQLException {
        String sql = """
            UPDATE matches SET status = ?, text_similarity_score = ?, 
                             image_similarity_score = ?, composite_similarity_score = ?
            WHERE id = ?
        """;

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, match.getStatus().name());
            stmt.setDouble(2, match.getTextSimilarityScore());
            stmt.setDouble(3, match.getImageSimilarityScore());
            stmt.setDouble(4, match.getCompositeSimilarityScore());
            stmt.setLong(5, match.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Match updated: {}", match.getId());
            }
        }
    }
    
    @Override
    public Optional<Match> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM matches WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToMatch(rs));
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public List<Match> findByLostItemId(Long lostItemId) throws SQLException {
        String sql = "SELECT * FROM matches WHERE lost_item_id = ? ORDER BY composite_similarity_score DESC";
        return findMatches(sql, lostItemId);
    }

    @Override
    public List<Match> findByFoundItemId(Long foundItemId) throws SQLException {
        String sql = "SELECT * FROM matches WHERE found_item_id = ? ORDER BY composite_similarity_score DESC";
        return findMatches(sql, foundItemId);
    }

    @Override
    public List<Match> findByUserId(Long userId) throws SQLException {
        String sql = """
            SELECT m.* FROM matches m
            JOIN items i ON (m.lost_item_id = i.id OR m.found_item_id = i.id)
            WHERE i.submitted_by = ?
            ORDER BY m.composite_similarity_score DESC
        """;
        return findMatches(sql, userId);
    }

    @Override
    public List<Match> findAll() throws SQLException {
        String sql = "SELECT * FROM matches ORDER BY matched_at DESC";
        List<Match> matches = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                matches.add(mapResultSetToMatch(rs));
            }
        }

        return matches;
    }

    private List<Match> findMatches(String sql, Long parameter) throws SQLException {
        List<Match> matches = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, parameter);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    matches.add(mapResultSetToMatch(rs));
                }
            }
        }

        return matches;
    }

    private Match mapResultSetToMatch(ResultSet rs) throws SQLException {
        Match match = new Match();
        match.setId(rs.getLong("id"));
        match.setLostItemId(rs.getLong("lost_item_id"));
        match.setFoundItemId(rs.getLong("found_item_id"));
        match.setTextSimilarityScore(rs.getDouble("text_similarity_score"));
        match.setImageSimilarityScore(rs.getDouble("image_similarity_score"));
        match.setCompositeSimilarityScore(rs.getDouble("composite_similarity_score"));
        match.setSerialNumberMatch(rs.getBoolean("serial_number_match"));
        match.setStatus(MatchStatus.valueOf(rs.getString("status")));
        
        Timestamp matchedAt = rs.getTimestamp("matched_at");
        if (matchedAt != null) {
            match.setMatchedAt(matchedAt.toLocalDateTime());
        }

        return match;
    }
}

package ke.chuka.university.lostfound.data.dao;

import ke.chuka.university.lostfound.domain.Match;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Match entities.
 * 
 * @author Senior Java Developer
 * @version 1.0
 */
public interface MatchDAO {
    Long save(Match match) throws SQLException;
    void update(Match match) throws SQLException;
    Optional<Match> findById(Long id) throws SQLException;
    List<Match> findByLostItemId(Long lostItemId) throws SQLException;
    List<Match> findByFoundItemId(Long foundItemId) throws SQLException;
    List<Match> findByUserId(Long userId) throws SQLException;
    List<Match> findAll() throws SQLException;
}

package ke.chuka.university.lostfound.data.dao;

import ke.chuka.university.lostfound.domain.Location;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface LocationDAO {
    List<Location> findAll() throws SQLException;
    Optional<Location> findById(Long id) throws SQLException;
}

package ke.chuka.university.lostfound.data.dao;

import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.domain.Location;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LocationDAOImpl implements LocationDAO {
    private final DatabaseManager dbManager;

    public LocationDAOImpl(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public List<Location> findAll() throws SQLException {
        String sql = "SELECT * FROM locations WHERE active = 1 ORDER BY zone_name";
        List<Location> locations = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                locations.add(mapResultSetToLocation(rs));
            }
        }

        return locations;
    }

    @Override
    public Optional<Location> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM locations WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToLocation(rs));
                }
            }
        }

        return Optional.empty();
    }

    private Location mapResultSetToLocation(ResultSet rs) throws SQLException {
        Location location = new Location();
        location.setId(rs.getLong("id"));
        location.setZoneName(rs.getString("zone_name"));
        location.setBuilding(rs.getString("building"));
        location.setDescription(rs.getString("description"));
        location.setActive(rs.getBoolean("active"));
        return location;
    }
}

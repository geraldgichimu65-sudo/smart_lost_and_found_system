package ke.chuka.university.lostfound.data.dao;

import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of ItemDAO.
 */
public class ItemDAOImpl implements ItemDAO {
    private static final Logger logger = LoggerFactory.getLogger(ItemDAOImpl.class);
    private final DatabaseManager dbManager;

    public ItemDAOImpl(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    @Override
    public Long save(Item item) throws SQLException {
        String sql = """
            INSERT INTO items (type, category, primary_color, brand_model, location_id, 
                             incident_date_time, description, serial_number, unique_markings, 
                             status, submitted_by, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, item.getType().name());
            stmt.setString(2, item.getCategory().name());
            stmt.setString(3, item.getPrimaryColor());
            stmt.setString(4, item.getBrandModel());
            stmt.setLong(5, item.getLocationId());
            stmt.setTimestamp(6, Timestamp.valueOf(item.getIncidentDateTime()));
            stmt.setString(7, item.getDescription());
            stmt.setString(8, item.getSerialNumber());
            stmt.setString(9, item.getUniqueMarkings());
            stmt.setString(10, item.getStatus().name());
            stmt.setLong(11, item.getSubmittedBy());
            stmt.setTimestamp(12, Timestamp.valueOf(item.getCreatedAt()));
            stmt.setTimestamp(13, Timestamp.valueOf(item.getUpdatedAt()));

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating item failed, no rows affected");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    item.setId(id);
                    logger.info("Item created with ID: {}", id);
                    return id;
                } else {
                    throw new SQLException("Creating item failed, no ID obtained");
                }
            }
        }
    }

    @Override
    public void update(Item item) throws SQLException {
        String sql = """
            UPDATE items 
            SET status = ?, updated_at = ?
            WHERE id = ?
        """;

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, item.getStatus().name());
            stmt.setTimestamp(2, Timestamp.valueOf(item.getUpdatedAt()));
            stmt.setLong(3, item.getId());

            stmt.executeUpdate();
            logger.debug("Item updated: {}", item.getId());
        }
    }

    @Override
    public Optional<Item> findById(Long id) throws SQLException {
        String sql = """
            SELECT i.*, l.zone_name, u.full_name 
            FROM items i
            JOIN locations l ON i.location_id = l.id
            JOIN users u ON i.submitted_by = u.id
            WHERE i.id = ?
        """;

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToItem(rs));
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public List<Item> findAll() throws SQLException {
        String sql = """
            SELECT i.*, l.zone_name, u.full_name 
            FROM items i
            JOIN locations l ON i.location_id = l.id
            JOIN users u ON i.submitted_by = u.id
            ORDER BY i.created_at DESC
        """;

        List<Item> items = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                items.add(mapResultSetToItem(rs));
            }
        }

        return items;
    }

    @Override
    public List<Item> findByUserId(Long userId) throws SQLException {
        String sql = """
            SELECT i.*, l.zone_name, u.full_name 
            FROM items i
            JOIN locations l ON i.location_id = l.id
            JOIN users u ON i.submitted_by = u.id
            WHERE i.submitted_by = ?
            ORDER BY i.created_at DESC
        """;

        List<Item> items = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        }

        return items;
    }

    @Override
    public List<Item> findByType(ItemType type) throws SQLException {
        String sql = """
            SELECT i.*, l.zone_name, u.full_name 
            FROM items i
            JOIN locations l ON i.location_id = l.id
            JOIN users u ON i.submitted_by = u.id
            WHERE i.type = ?
            ORDER BY i.created_at DESC
        """;

        List<Item> items = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, type.name());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        }

        return items;
    }

    @Override
    public List<Item> findByTypeAndStatus(ItemType type, ItemStatus status) throws SQLException {
        String sql = """
            SELECT i.*, l.zone_name, u.full_name 
            FROM items i
            JOIN locations l ON i.location_id = l.id
            JOIN users u ON i.submitted_by = u.id
            WHERE i.type = ? AND i.status = ?
            ORDER BY i.created_at DESC
        """;

        List<Item> items = new ArrayList<>();

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, type.name());
            stmt.setString(2, status.name());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToItem(rs));
                }
            }
        }

        return items;
    }

    @Override
    public void delete(Long id) throws SQLException {
        String sql = "DELETE FROM items WHERE id = ?";

        try (Connection conn = dbManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            stmt.executeUpdate();
            logger.info("Item deleted: {}", id);
        }
    }

    private Item mapResultSetToItem(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setId(rs.getLong("id"));
        item.setType(ItemType.valueOf(rs.getString("type")));
        item.setCategory(ItemCategory.valueOf(rs.getString("category")));
        item.setPrimaryColor(rs.getString("primary_color"));
        item.setBrandModel(rs.getString("brand_model"));
        item.setLocationId(rs.getLong("location_id"));
        item.setLocationName(rs.getString("zone_name"));
        
        Timestamp incidentDateTime = rs.getTimestamp("incident_date_time");
        if (incidentDateTime != null) {
            item.setIncidentDateTime(incidentDateTime.toLocalDateTime());
        }
        
        item.setDescription(rs.getString("description"));
        item.setSerialNumber(rs.getString("serial_number"));
        item.setUniqueMarkings(rs.getString("unique_markings"));
        item.setStatus(ItemStatus.valueOf(rs.getString("status")));
        item.setSubmittedBy(rs.getLong("submitted_by"));
        item.setSubmitterName(rs.getString("full_name"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            item.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            item.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return item;
    }
}

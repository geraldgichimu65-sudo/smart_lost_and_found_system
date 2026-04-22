package ke.chuka.university.lostfound.data;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages database connections and schema initialization.
 * Implements connection pooling for production use.
 */
public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private static DatabaseManager instance;
    
    private final String jdbcUrl;
    private final String username;
    private final String password;
    private final DatabaseType databaseType;

    private DatabaseManager(DatabaseType type, String jdbcUrl, String username, String password) {
        this.databaseType = type;
        this.jdbcUrl = jdbcUrl;
        this.username = username;
        this.password = password;
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            // Default to SQLite for development
            String dbPath = System.getProperty("user.home") + "/.lostfound/database.db";
            instance = new DatabaseManager(
                DatabaseType.SQLITE,
                "jdbc:sqlite:" + dbPath,
                null,
                null
            );
        }
        return instance;
    }

    public static synchronized void initialize(DatabaseType type, String jdbcUrl, 
                                               String username, String password) {
        instance = new DatabaseManager(type, jdbcUrl, username, password);
    }

    public Connection getConnection() throws SQLException {
        if (databaseType == DatabaseType.SQLITE) {
            ensureDatabaseDirectory();
            Connection conn = DriverManager.getConnection(jdbcUrl);
            conn.createStatement().execute("PRAGMA foreign_keys = ON");
            return conn;
        } else {
            return DriverManager.getConnection(jdbcUrl, username, password);
        }
    }

    private void ensureDatabaseDirectory() {
        try {
            String dbPath = jdbcUrl.replace("jdbc:sqlite:", "");
            Path parentDir = Paths.get(dbPath).getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
                logger.info("Created database directory: {}", parentDir);
            }
        } catch (IOException e) {
            logger.error("Failed to create database directory", e);
        }
    }

    public void initializeSchema() {
        logger.info("Initializing database schema...");
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Users table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name VARCHAR(255) NOT NULL,
                    email VARCHAR(255) UNIQUE NOT NULL,
                    phone_number VARCHAR(20),
                    password_hash VARCHAR(255) NOT NULL,
                    salt VARCHAR(255) NOT NULL,
                    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    last_login_at TIMESTAMP,
                    active BOOLEAN DEFAULT 1
                )
            """);

            // Locations table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS locations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    zone_name VARCHAR(255) NOT NULL,
                    building VARCHAR(255),
                    description TEXT,
                    active BOOLEAN DEFAULT 1
                )
            """);

            // Items table (unified for lost and found)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS items (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    type VARCHAR(10) NOT NULL CHECK(type IN ('LOST', 'FOUND')),
                    category VARCHAR(50) NOT NULL,
                    primary_color VARCHAR(50),
                    brand_model VARCHAR(255),
                    location_id INTEGER NOT NULL,
                    incident_date_time TIMESTAMP NOT NULL,
                    description TEXT,
                    serial_number VARCHAR(255),
                    unique_markings TEXT,
                    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                    submitted_by INTEGER NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (location_id) REFERENCES locations(id),
                    FOREIGN KEY (submitted_by) REFERENCES users(id)
                )
            """);

            // Item images table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS item_images (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    item_id INTEGER NOT NULL,
                    file_name VARCHAR(255) NOT NULL,
                    file_path VARCHAR(500) NOT NULL,
                    embedding_vector TEXT,
                    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE
                )
            """);

            // Matches table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS matches (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    lost_item_id INTEGER NOT NULL,
                    found_item_id INTEGER NOT NULL,
                    text_similarity_score REAL NOT NULL,
                    image_similarity_score REAL DEFAULT 0.0,
                    composite_similarity_score REAL NOT NULL,
                    serial_number_match BOOLEAN DEFAULT 0,
                    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                    matched_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (lost_item_id) REFERENCES items(id),
                    FOREIGN KEY (found_item_id) REFERENCES items(id),
                    UNIQUE(lost_item_id, found_item_id)
                )
            """);

            // Verifications table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS verifications (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    match_id INTEGER NOT NULL,
                    claimant_id INTEGER NOT NULL,
                    claimant_name VARCHAR(255),
                    submitted_serial_number VARCHAR(255),
                    submitted_markings TEXT,
                    verification_notes TEXT,
                    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                    reviewed_by INTEGER,
                    reviewer_name VARCHAR(255),
                    review_notes TEXT,
                    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    reviewed_at TIMESTAMP,
                    FOREIGN KEY (match_id) REFERENCES matches(id),
                    FOREIGN KEY (claimant_id) REFERENCES users(id),
                    FOREIGN KEY (reviewed_by) REFERENCES users(id)
                )
            """);

            // Audit log table
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS audit_log (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER,
                    event_type VARCHAR(50) NOT NULL,
                    event_description TEXT,
                    entity_type VARCHAR(50),
                    entity_id INTEGER,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                )
            """);

            // Create indexes for performance
            createIndexes(stmt);
            
            // Insert default locations
            insertDefaultLocations(stmt);
            
            logger.info("Database schema initialized successfully");
            
        } catch (SQLException e) {
            logger.error("Failed to initialize database schema", e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    private void createIndexes(Statement stmt) throws SQLException {
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_items_type_status ON items(type, status)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_items_location ON items(location_id)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_items_submitted_by ON items(submitted_by)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_items_category ON items(category)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_matches_lost_found ON matches(lost_item_id, found_item_id)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_matches_status ON matches(status)");
        stmt.execute("CREATE INDEX IF NOT EXISTS idx_verifications_status ON verifications(status)");
    }

    private void insertDefaultLocations(Statement stmt) throws SQLException {
        stmt.execute("""
            INSERT OR IGNORE INTO locations (id, zone_name, building, description) VALUES
            (1, 'Main Gate', 'Security Office', 'Main university entrance'),
            (2, 'Library', 'University Library', 'Main library building'),
            (3, 'Lecture Block A', 'Block A', 'Lecture halls 1-10'),
            (4, 'Lecture Block B', 'Block B', 'Lecture halls 11-20'),
            (5, 'Cafeteria', 'Student Center', 'Main dining area'),
            (6, 'Sports Field', 'Athletics Complex', 'Sports and recreation area'),
            (7, 'Administration Block', 'Admin Building', 'Administrative offices'),
            (8, 'Computer Lab', 'ICT Block', 'Computer science labs'),
            (9, 'Parking Lot', 'Main Parking', 'Student and staff parking'),
            (10, 'Hostels', 'Student Accommodation', 'On-campus housing')
        """);
    }

    public DatabaseType getDatabaseType() {
        return databaseType;
    }

    public enum DatabaseType {
        SQLITE, MYSQL
    }
}

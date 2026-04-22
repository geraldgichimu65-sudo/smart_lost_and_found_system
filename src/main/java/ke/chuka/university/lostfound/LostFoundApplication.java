package ke.chuka.university.lostfound;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.service.*;
import ke.chuka.university.lostfound.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Main application entry point for the Lost and Found System.
 */
public class LostFoundApplication extends Application {
    private static final Logger logger = LoggerFactory.getLogger(LostFoundApplication.class);
    private static final String APP_TITLE = "Chuka University - Lost & Found System";
    private static final int WINDOW_WIDTH = 500;
    private static final int WINDOW_HEIGHT = 600;

    private static ServiceRegistry serviceRegistry;

    @Override
    public void init() throws Exception {
        logger.info("Initializing Lost and Found System...");
        
        // Initialize database
        DatabaseManager dbManager = DatabaseManager.getInstance();
        dbManager.initializeSchema();
        
        // Setup admin account
        setupAdminAccount();

        // Initialize services
        initializeServices();

        logger.info("System initialization complete");
    }
    
    /**
     * Sets up the default administrator account.
     */
    private void setupAdminAccount() {
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            SecurityService securityService = new SecurityService();
            
            try (var conn = dbManager.getConnection();
                 var checkStmt = conn.prepareStatement(
                     "SELECT id FROM users WHERE email = ?")) {
                
                checkStmt.setString(1, "admin@chuka.ac.ke");
                var rs = checkStmt.executeQuery();
                
                if (!rs.next()) {
                    // Create admin account
                    String salt = securityService.generateSalt();
                    String passwordHash = securityService.hashPassword("admin123!", salt);
                    
                    try (var insertStmt = conn.prepareStatement(
                         "INSERT INTO users (full_name, email, phone_number, password_hash, " +
                         "salt, role, active, created_at) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, datetime('now'))")) {
                        
                        insertStmt.setString(1, "System Administrator");
                        insertStmt.setString(2, "admin@chuka.ac.ke");
                        insertStmt.setString(3, "+254700000000");
                        insertStmt.setString(4, passwordHash);
                        insertStmt.setString(5, salt);
                        insertStmt.setString(6, "ADMIN");
                        insertStmt.setBoolean(7, true);
                        
                        insertStmt.executeUpdate();
                        logger.info("✅ Admin account created: admin@chuka.ac.ke / admin123!");
                    }
                } else {
                    logger.info("Admin account already exists: admin@chuka.ac.ke");
                }
            }
        } catch (Exception e) {
            logger.error("Failed to setup admin account", e);
        }
    }

    private void initializeServices() {
        String imageStoragePath = System.getProperty("user.home") + "/.lostfound/images";
        
        SecurityService securityService = new SecurityService();
        ImageProcessingService imageProcessingService = 
            new ImageProcessingService(imageStoragePath, securityService);
        ImageMatchingService imageMatchingService = new ImageMatchingService();
        MatchingEngine matchingEngine = new MatchingEngine(imageMatchingService);

        serviceRegistry = new ServiceRegistry(
            securityService,
            imageProcessingService,
            imageMatchingService,
            matchingEngine
        );

        logger.info("Services initialized successfully");
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load login screen
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/LoginView.fxml")
            );
            Parent root = loader.load();

            Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
            scene.getStylesheets().add(
                getClass().getResource("/css/application.css").toExternalForm()
            );

            primaryStage.setTitle(APP_TITLE);
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
            primaryStage.show();

            logger.info("Application UI loaded successfully");

        } catch (IOException e) {
            logger.error("Failed to load application UI", e);
            showErrorAndExit("Failed to start application. Please check logs.");
        }
    }

    @Override
    public void stop() {
        logger.info("Shutting down application...");
        
        if (serviceRegistry != null && serviceRegistry.getImageMatchingService() != null) {
            serviceRegistry.getImageMatchingService().close();
        }

        logger.info("Application shutdown complete");
    }

    private void showErrorAndExit(String message) {
        logger.error(message);
        System.exit(1);
    }

    public static ServiceRegistry getServiceRegistry() {
        return serviceRegistry;
    }

    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Service registry for dependency injection.
     */
    public static class ServiceRegistry {
        private final SecurityService securityService;
        private final ImageProcessingService imageProcessingService;
        private final ImageMatchingService imageMatchingService;
        private final MatchingEngine matchingEngine;

        public ServiceRegistry(SecurityService securityService,
                              ImageProcessingService imageProcessingService,
                              ImageMatchingService imageMatchingService,
                              MatchingEngine matchingEngine) {
            this.securityService = securityService;
            this.imageProcessingService = imageProcessingService;
            this.imageMatchingService = imageMatchingService;
            this.matchingEngine = matchingEngine;
        }

        public SecurityService getSecurityService() {
            return securityService;
        }

        public ImageProcessingService getImageProcessingService() {
            return imageProcessingService;
        }

        public ImageMatchingService getImageMatchingService() {
            return imageMatchingService;
        }

        public MatchingEngine getMatchingEngine() {
            return matchingEngine;
        }
    }
}

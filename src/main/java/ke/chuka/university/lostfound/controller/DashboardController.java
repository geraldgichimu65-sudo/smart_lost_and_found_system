package ke.chuka.university.lostfound.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.data.dao.ItemDAO;
import ke.chuka.university.lostfound.data.dao.ItemDAOImpl;
import ke.chuka.university.lostfound.data.dao.MatchDAO;
import ke.chuka.university.lostfound.data.dao.MatchDAOImpl;
import ke.chuka.university.lostfound.data.dao.VerificationDAO;
import ke.chuka.university.lostfound.data.dao.VerificationDAOImpl;
import ke.chuka.university.lostfound.domain.Item;
import ke.chuka.university.lostfound.domain.ItemType;
import ke.chuka.university.lostfound.domain.Match;
import ke.chuka.university.lostfound.domain.MatchStatus;
import ke.chuka.university.lostfound.domain.Verification;
import ke.chuka.university.lostfound.domain.VerificationStatus;
import ke.chuka.university.lostfound.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for the main dashboard view.
 * Provides role-based interface for both regular users and administrators.
 * 
 * Features:
 * - Item reporting (lost/found)
 * - Match notifications with badge counter
 * - Activity tracking and statistics
 * - Role-based UI adaptation
 * - Navigation to specialized views
 * 
 * @author Senior Java Developer
 * @version 1.0
 * @since 2024
 */
public class DashboardController {
    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    @FXML private Label userNameLabel;
    @FXML private Button notificationButton;
    @FXML private Label notificationBadge;
    @FXML private HBox userActionCards;
    @FXML private HBox adminActionCards;
    @FXML private javafx.scene.layout.BorderPane dashboardPane;
    
    @FXML private Text totalReportsLabel;
    @FXML private Text activeMatchesLabel;
    @FXML private Text pendingClaimsLabel;
    
    @FXML private TableView<ItemTableRow> recentActivityTable;
    @FXML private TableColumn<ItemTableRow, String> typeColumn;
    @FXML private TableColumn<ItemTableRow, String> categoryColumn;
    @FXML private TableColumn<ItemTableRow, String> descriptionColumn;
    @FXML private TableColumn<ItemTableRow, String> locationColumn;
    @FXML private TableColumn<ItemTableRow, String> dateColumn;
    @FXML private TableColumn<ItemTableRow, String> statusColumn;

    private ItemDAO itemDAO;
    private MatchDAO matchDAO;
    private VerificationDAO verificationDAO;

    /**
     * Initializes the controller after FXML injection.
     * Configures UI based on user role (admin vs regular user),
     * sets up table columns, and loads dashboard data.
     */
    @FXML
    public void initialize() {
        itemDAO = new ItemDAOImpl(DatabaseManager.getInstance());
        matchDAO = new MatchDAOImpl(DatabaseManager.getInstance());
        verificationDAO = new VerificationDAOImpl(DatabaseManager.getInstance());
        matchDAO = new MatchDAOImpl(DatabaseManager.getInstance());
        
        // Set user name
        String userName = SessionManager.getInstance().getCurrentUser().getFullName();
        userNameLabel.setText("Welcome, " + userName);
        
        // Initialize notification badge (hidden by default)
        if (notificationBadge != null) {
            notificationBadge.setVisible(false);
            notificationBadge.setManaged(false);
        }
        
        // Configure UI based on role
        if (SessionManager.getInstance().isAdmin()) {
            // Admin view - hide user action cards, show admin cards
            userActionCards.setVisible(false);
            userActionCards.setManaged(false);
            adminActionCards.setVisible(true);
            adminActionCards.setManaged(true);
        } else {
            // Regular user view
            userActionCards.setVisible(true);
            userActionCards.setManaged(true);
            adminActionCards.setVisible(false);
            adminActionCards.setManaged(false);
        }
        
        // Setup table columns
        setupTableColumns();
        
        // Load data
        loadDashboardData();
    }

    /**
     * Configures table columns with cell value factories and custom styling.
     */
    private void setupTableColumns() {
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Style status column
        statusColumn.setCellFactory(column -> new TableCell<ItemTableRow, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    String styleClass = switch (status) {
                        case "ACTIVE" -> "status-active";
                        case "MATCHED" -> "status-matched";
                        case "CLAIMED" -> "status-claimed";
                        default -> "status-closed";
                    };
                    setStyle("-fx-background-color: " + getColorForStatus(status) + 
                           "; -fx-text-fill: white; -fx-padding: 5px; -fx-background-radius: 5px;");
                }
            }
            
            private String getColorForStatus(String status) {
                return switch (status) {
                    case "ACTIVE" -> "#3498db";
                    case "MATCHED" -> "#f39c12";
                    case "CLAIMED" -> "#27ae60";
                    default -> "#95a5a6";
                };
            }
        });
    }

    /**
     * Loads dashboard data including user items, matches, and statistics.
     * Updates all UI components with current data from the database.
     */
    /**
     * Loads and displays dashboard data including statistics and recent activity.
     * Updates in real-time from database.
     * For admins: shows system-wide statistics
     * For users: shows personal statistics
     */
    private void loadDashboardData() {
        try {
            boolean isAdmin = SessionManager.getInstance().isAdmin();
            Long userId = SessionManager.getInstance().getCurrentUser().getId();
            
            List<Item> displayItems;
            List<Match> displayMatches;
            int pendingClaims;
            
            if (isAdmin) {
                // Admin view - system-wide statistics
                displayItems = itemDAO.findAll();
                displayMatches = matchDAO.findAll();
                
                // Count PENDING matches across entire system
                long activeMatchCount = displayMatches.stream()
                    .filter(m -> m.getStatus() == MatchStatus.PENDING)
                    .count();
                
                // Count pending verifications across entire system
                pendingClaims = verificationDAO.countPending();
                
                // Update statistics
                totalReportsLabel.setText(String.valueOf(displayItems.size()));
                activeMatchesLabel.setText(String.valueOf(activeMatchCount));
                pendingClaimsLabel.setText(String.valueOf(pendingClaims));
                
                // Admin doesn't need notification badge
                if (notificationBadge != null) {
                    notificationBadge.setVisible(false);
                    notificationBadge.setManaged(false);
                }
                
            } else {
                // Regular user view - personal statistics
                displayItems = itemDAO.findByUserId(userId);
                displayMatches = matchDAO.findByUserId(userId);
                
                // Count only PENDING matches for this user
                long activeMatchCount = displayMatches.stream()
                    .filter(m -> m.getStatus() == MatchStatus.PENDING)
                    .count();
                
                // Count pending claims for user's matches
                pendingClaims = 0;
                for (Match match : displayMatches) {
                    List<Verification> verifications = verificationDAO.findByMatchId(match.getId());
                    for (Verification v : verifications) {
                        if (v.getStatus() == VerificationStatus.PENDING) {
                            pendingClaims++;
                        }
                    }
                }
                
                // Update statistics
                totalReportsLabel.setText(String.valueOf(displayItems.size()));
                activeMatchesLabel.setText(String.valueOf(activeMatchCount));
                pendingClaimsLabel.setText(String.valueOf(pendingClaims));
                
                // Update notification badge for user
                updateNotificationBadge((int) activeMatchCount);
            }
            
            // Load recent activity table
            ObservableList<ItemTableRow> rows = FXCollections.observableArrayList();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
            
            // Limit to most recent 20 items for performance
            int itemCount = 0;
            for (Item item : displayItems) {
                if (itemCount >= 20) break;
                rows.add(new ItemTableRow(
                    item.getType().getDisplayName(),
                    item.getCategory().getDisplayName(),
                    truncate(item.getDescription(), 50),
                    item.getLocationName(),
                    item.getIncidentDateTime().format(formatter),
                    item.getStatus().name()
                ));
                itemCount++;
            }
            
            recentActivityTable.setItems(rows);
            
        } catch (SQLException e) {
            logger.error("Failed to load dashboard data", e);
            showError("Failed to load dashboard data");
        }
    }

    /**
     * Handles click event to show the report lost item form.
     *
     * @param event the mouse event
     */
    @FXML
    private void showReportLostForm(MouseEvent event) {
        navigateToReportForm(ItemType.LOST);
    }

    /**
     * Handles click event to show the report found item form.
     *
     * @param event the mouse event
     */
    @FXML
    private void showReportFoundForm(MouseEvent event) {
        navigateToReportForm(ItemType.FOUND);
    }
    
    /**
     * Shows the notifications view with matches and claim options.
     */
    @FXML
    private void showNotifications(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/NotificationsView.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) userNameLabel.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            stage.setScene(scene);
            
        } catch (IOException e) {
            logger.error("Failed to load notifications view", e);
            showError("Failed to open notifications");
        }
    }

    /**
     * Navigates to the item reporting form with the specified item type.
     *
     * @param type the item type (LOST or FOUND)
     */
    private void navigateToReportForm(ItemType type) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/ReportItemView.fxml")
            );
            Parent root = loader.load();
            
            ReportItemController controller = loader.getController();
            controller.setItemType(type);
            
            Stage stage = (Stage) userNameLabel.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            stage.setScene(scene);
            
        } catch (IOException e) {
            logger.error("Failed to load report form", e);
            showError("Failed to open report form");
        }
    }

    /**
     * Shows detailed view of user's reports.
     *
     * @param event the mouse event
     */
    @FXML
    private void showMyReports(MouseEvent event) {
        navigateToView("/fxml/MyReportsView.fxml");
    }

    /**
     * Shows system overview for administrators.
     * Displays comprehensive statistics about all system activity.
     *
     * @param event the mouse event
     */
    @FXML
    private void showSystemOverview(MouseEvent event) {
        navigateToView("/fxml/SystemOverviewView.fxml");
    }

    /**
     * Shows the admin panel (handles both MouseEvent from cards and ActionEvent from buttons).
     */
    @FXML
    private void showAdminPanel(MouseEvent event) {
        navigateToAdminPanel();
    }
    
    private void navigateToAdminPanel() {
        try {
            logger.info("Loading admin panel...");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AdminPanelView.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) userNameLabel.getScene().getWindow();
            Scene scene = new Scene(root, 1400, 900);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            stage.setScene(scene);
            logger.info("Admin panel loaded successfully");
            
        } catch (IOException e) {
            logger.error("Failed to load admin panel", e);
            e.printStackTrace();
            showError("Failed to open admin panel: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error loading admin panel", e);
            e.printStackTrace();
            showError("Unexpected error: " + e.getMessage());
        }
    }
    
    private void navigateToView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            
            Stage stage = (Stage) userNameLabel.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            stage.setScene(scene);
            
        } catch (IOException e) {
            logger.error("Failed to load view: {}", fxmlPath, e);
            showError("Failed to load view");
        }
    }

    /**
     * Handles user logout.
     * Clears session and returns to login screen.
     *
     * @param event the action event
     */
    @FXML
    private void handleLogout(ActionEvent event) {
        SessionManager.getInstance().logout();
        logger.info("User logged out");
        
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/LoginView.fxml")
            );
            Parent root = loader.load();
            
            Stage stage = (Stage) userNameLabel.getScene().getWindow();
            Scene scene = new Scene(root, 800, 650);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            stage.setScene(scene);
            stage.centerOnScreen();
            
        } catch (IOException e) {
            logger.error("Failed to return to login", e);
        }
    }

    /**
     * Displays an error alert to the user.
     *
     * @param message the error message
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Truncates text to specified length with ellipsis.
     *
     * @param text the text to truncate
     * @param length maximum length
     * @return truncated text
     */
    private String truncate(String text, int length) {
        if (text == null) return "";
        return text.length() > length ? text.substring(0, length) + "..." : text;
    }
    
    /**
     * Updates the notification badge with the current match count.
     * Shows/hides the badge based on whether there are matches.
     *
     * @param count the number of matches
     */
    private void updateNotificationBadge(int count) {
        if (count > 0) {
            notificationBadge.setText(String.valueOf(count));
            notificationBadge.setVisible(true);
            notificationBadge.setManaged(true);
        } else {
            notificationBadge.setVisible(false);
            notificationBadge.setManaged(false);
        }
    }

    /**
     * Data Transfer Object for item table rows.
     * Provides a simplified, immutable view of Item entities for table display.
     */
    public static class ItemTableRow {
        private final String type;
        private final String category;
        private final String description;
        private final String location;
        private final String date;
        private final String status;

        public ItemTableRow(String type, String category, String description, 
                           String location, String date, String status) {
            this.type = type;
            this.category = category;
            this.description = description;
            this.location = location;
            this.date = date;
            this.status = status;
        }

        public String getType() { return type; }
        public String getCategory() { return category; }
        public String getDescription() { return description; }
        public String getLocation() { return location; }
        public String getDate() { return date; }
        public String getStatus() { return status; }
    }
}

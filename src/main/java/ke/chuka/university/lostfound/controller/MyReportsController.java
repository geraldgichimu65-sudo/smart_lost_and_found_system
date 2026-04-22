package ke.chuka.university.lostfound.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.data.dao.ItemDAO;
import ke.chuka.university.lostfound.data.dao.ItemDAOImpl;
import ke.chuka.university.lostfound.domain.Item;
import ke.chuka.university.lostfound.domain.ItemType;
import ke.chuka.university.lostfound.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller for My Reports view.
 * 
 * @author Senior Java Developer
 * @version 1.0
 */
public class MyReportsController {
    private static final Logger logger = LoggerFactory.getLogger(MyReportsController.class);
    
    @FXML private VBox reportsContainer;
    @FXML private Label statsLabel;
    
    private final ItemDAO itemDAO;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
    
    public MyReportsController() {
        this.itemDAO = new ItemDAOImpl(DatabaseManager.getInstance());
    }
    
    @FXML
    public void initialize() {
        loadReports();
    }
    
    private void loadReports() {
        try {
            Long userId = SessionManager.getInstance().getCurrentUser().getId();
            List<Item> userItems = itemDAO.findByUserId(userId);
            
            if (userItems.isEmpty()) {
                showEmptyState();
                return;
            }
            
            // Update stats
            long lostCount = userItems.stream().filter(i -> i.getType() == ItemType.LOST).count();
            long foundCount = userItems.stream().filter(i -> i.getType() == ItemType.FOUND).count();
            statsLabel.setText(String.format("Total: %d | Lost: %d | Found: %d", 
                userItems.size(), lostCount, foundCount));
            
            // Display items
            reportsContainer.getChildren().clear();
            for (Item item : userItems) {
                reportsContainer.getChildren().add(createReportCard(item));
            }
            
        } catch (SQLException e) {
            logger.error("Failed to load reports", e);
            showErrorState();
        }
    }
    
    private VBox createReportCard(Item item) {
        VBox card = new VBox(8);
        card.getStyleClass().add("report-card");
        card.setPadding(new Insets(15));
        
        // Header
        Label header = new Label(item.getType().getDisplayName() + " - " + item.getCategory().getDisplayName());
        header.getStyleClass().add("report-header");
        
        // Description
        Label description = new Label("Description: " + item.getDescription());
        description.setWrapText(true);
        description.getStyleClass().add("report-text");
        
        // Location
        Label location = new Label("📍 Location: " + item.getLocationName());
        location.getStyleClass().add("report-text");
        
        // Date
        Label date = new Label("📅 Date: " + item.getIncidentDateTime().format(formatter));
        date.getStyleClass().add("report-text");
        
        // Status
        Label status = new Label("Status: " + item.getStatus().name());
        status.getStyleClass().addAll("report-text", "status-" + item.getStatus().name().toLowerCase());
        
        card.getChildren().addAll(header, description, location, date, status);
        
        // Serial number if available
        if (item.getSerialNumber() != null && !item.getSerialNumber().isEmpty()) {
            Label serial = new Label("🔢 Serial: " + item.getSerialNumber());
            serial.getStyleClass().add("report-text");
            card.getChildren().add(serial);
        }
        
        return card;
    }
    
    private void showEmptyState() {
        reportsContainer.getChildren().clear();
        statsLabel.setText("Total: 0");
        
        VBox emptyState = new VBox(15);
        emptyState.getStyleClass().add("empty-state");
        emptyState.setPadding(new Insets(50));
        
        Label icon = new Label("📋");
        icon.setStyle("-fx-font-size: 48px;");
        
        Label message = new Label("No Reports Yet");
        message.getStyleClass().add("empty-state-title");
        
        Label hint = new Label("You haven't reported any items yet.\nClick 'Report Lost Item' or 'Report Found Item' to get started.");
        hint.getStyleClass().add("empty-state-text");
        hint.setWrapText(true);
        
        emptyState.getChildren().addAll(icon, message, hint);
        reportsContainer.getChildren().add(emptyState);
    }
    
    private void showErrorState() {
        reportsContainer.getChildren().clear();
        statsLabel.setText("Error");
        
        Label error = new Label("❌ Failed to load reports. Please try again.");
        error.getStyleClass().add("error-text");
        reportsContainer.getChildren().add(error);
    }
    
    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/DashboardView.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) reportsContainer.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            stage.setScene(scene);
            
        } catch (Exception e) {
            logger.error("Failed to navigate back", e);
        }
    }
}

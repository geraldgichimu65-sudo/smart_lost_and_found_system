package ke.chuka.university.lostfound.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ke.chuka.university.lostfound.LostFoundApplication;
import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.data.dao.*;
import ke.chuka.university.lostfound.domain.*;
import ke.chuka.university.lostfound.service.ImageProcessingService;
import ke.chuka.university.lostfound.service.MatchingEngine;
import ke.chuka.university.lostfound.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for reporting lost/found items.
 */
public class ReportItemController {
    private static final Logger logger = LoggerFactory.getLogger(ReportItemController.class);

    @FXML private Text formTitleLabel;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private ComboBox<String> colorComboBox;
    @FXML private TextField brandModelField;
    @FXML private ComboBox<Location> locationComboBox;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField serialNumberField;
    @FXML private TextArea uniqueMarkingsArea;
    @FXML private Label imageCountLabel;
    @FXML private HBox imagePreviewBox;
    @FXML private Label messageLabel;

    private ItemType itemType;
    private List<File> selectedImages = new ArrayList<>();
    private ItemDAO itemDAO;
    private LocationDAO locationDAO;
    private MatchDAO matchDAO;
    private ImageProcessingService imageProcessingService;
    private MatchingEngine matchingEngine;

    @FXML
    public void initialize() {
        itemDAO = new ItemDAOImpl(DatabaseManager.getInstance());
        locationDAO = new LocationDAOImpl(DatabaseManager.getInstance());
        matchDAO = new MatchDAOImpl(DatabaseManager.getInstance());
        imageProcessingService = LostFoundApplication.getServiceRegistry().getImageProcessingService();
        matchingEngine = LostFoundApplication.getServiceRegistry().getMatchingEngine();
        
        // Populate dropdowns
        populateCategories();
        populateColors();
        loadLocations();
        
        // Set default date to today
        datePicker.setValue(LocalDate.now());
    }

    public void setItemType(ItemType type) {
        this.itemType = type;
        formTitleLabel.setText("Report " + type.getDisplayName() + " Item");
    }

    private void populateCategories() {
        for (ItemCategory category : ItemCategory.values()) {
            categoryComboBox.getItems().add(category.getDisplayName());
        }
    }

    private void populateColors() {
        String[] colors = {"Black", "White", "Gray", "Silver", "Red", "Blue", 
                          "Green", "Yellow", "Orange", "Purple", "Pink", "Brown", "Other"};
        colorComboBox.getItems().addAll(colors);
    }

    private void loadLocations() {
        try {
            List<Location> locations = locationDAO.findAll();
            locationComboBox.getItems().addAll(locations);
            
            // Custom cell factory to display location names
            locationComboBox.setCellFactory(param -> new ListCell<Location>() {
                @Override
                protected void updateItem(Location location, boolean empty) {
                    super.updateItem(location, empty);
                    setText(empty || location == null ? null : location.getFullName());
                }
            });
            
            locationComboBox.setButtonCell(new ListCell<Location>() {
                @Override
                protected void updateItem(Location location, boolean empty) {
                    super.updateItem(location, empty);
                    setText(empty || location == null ? null : location.getFullName());
                }
            });
            
        } catch (SQLException e) {
            logger.error("Failed to load locations", e);
            showError("Failed to load locations");
        }
    }

    @FXML
    private void addPhotos(ActionEvent event) {
        if (selectedImages.size() >= 3) {
            showError("Maximum 3 images allowed");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Images");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.jpg", "*.jpeg", "*.png")
        );

        List<File> files = fileChooser.showOpenMultipleDialog(
            categoryComboBox.getScene().getWindow()
        );

        if (files != null) {
            for (File file : files) {
                if (selectedImages.size() < 3) {
                    if (imageProcessingService.validateImage(file)) {
                        selectedImages.add(file);
                    } else {
                        showError("Invalid image: " + file.getName());
                    }
                }
            }
            updateImagePreview();
        }
    }

    private void updateImagePreview() {
        imageCountLabel.setText(selectedImages.size() + " image(s) selected");
        imagePreviewBox.getChildren().clear();
        
        for (int i = 0; i < selectedImages.size(); i++) {
            final int index = i;
            Button removeBtn = new Button("❌ " + selectedImages.get(i).getName());
            removeBtn.setOnAction(e -> {
                selectedImages.remove(index);
                updateImagePreview();
            });
            imagePreviewBox.getChildren().add(removeBtn);
        }
    }

    @FXML
    private void submitReport(ActionEvent event) {
        // Validate required fields
        if (!validateForm()) {
            return;
        }

        try {
            // Create item
            Item item = buildItemFromForm();
            
            // Save to database
            Long itemId = itemDAO.save(item);
            item.setId(itemId);
            
            logger.info("Item report submitted: {}", itemId);
            
            // Process and store images (simplified - would integrate with ImageMatchingService)
            for (File imageFile : selectedImages) {
                try {
                    imageProcessingService.processAndStoreImage(imageFile);
                } catch (IOException e) {
                    logger.error("Failed to process image", e);
                }
            }
            
            // Run matching engine
            runMatchingEngine(item);
            
            // Show success and return to dashboard
            showSuccess("Report submitted successfully!");
            
            // Navigate back after 2 seconds
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    javafx.application.Platform.runLater(this::backToDashboard);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
            
        } catch (SQLException e) {
            logger.error("Failed to submit report", e);
            showError("Failed to submit report: " + e.getMessage());
        }
    }

    private boolean validateForm() {
        if (categoryComboBox.getValue() == null) {
            showError("Please select a category");
            return false;
        }
        
        if (locationComboBox.getValue() == null) {
            showError("Please select a location");
            return false;
        }
        
        if (datePicker.getValue() == null) {
            showError("Please select a date");
            return false;
        }
        
        return true;
    }

    private Item buildItemFromForm() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        
        // Parse time
        LocalTime time = LocalTime.now();
        if (timeField.getText() != null && !timeField.getText().trim().isEmpty()) {
            try {
                time = LocalTime.parse(timeField.getText());
            } catch (Exception e) {
                logger.warn("Invalid time format, using current time");
            }
        }
        
        LocalDateTime incidentDateTime = LocalDateTime.of(datePicker.getValue(), time);
        
        Item item = new Item();
        item.setType(itemType);
        item.setCategory(ItemCategory.fromString(categoryComboBox.getValue()));
        item.setPrimaryColor(colorComboBox.getValue());
        item.setBrandModel(brandModelField.getText());
        item.setLocationId(locationComboBox.getValue().getId());
        item.setLocationName(locationComboBox.getValue().getFullName());
        item.setIncidentDateTime(incidentDateTime);
        item.setDescription(descriptionArea.getText());
        item.setSerialNumber(serialNumberField.getText());
        item.setUniqueMarkings(uniqueMarkingsArea.getText());
        item.setStatus(ItemStatus.ACTIVE);
        item.setSubmittedBy(currentUser.getId());
        item.setSubmitterName(currentUser.getFullName());
        
        return item;
    }

    private void runMatchingEngine(Item newItem) {
        try {
            // Get counterpart items (if lost, get found items and vice versa)
            ItemType counterpartType = newItem.getType().getCounterpart();
            List<Item> counterpartItems = itemDAO.findByTypeAndStatus(
                counterpartType, ItemStatus.ACTIVE
            );
            
            // Find matches
            List<Match> matches = matchingEngine.findMatches(newItem, counterpartItems);
            
            if (!matches.isEmpty()) {
                logger.info("Found {} potential matches for item {}", matches.size(), newItem.getId());
                
                // Save matches to database
                for (Match match : matches) {
                    try {
                        matchDAO.save(match);
                        logger.info("Saved match: {} with score {}%", match.getId(), match.getPercentageScore());
                    } catch (SQLException e) {
                        logger.error("Failed to save match", e);
                    }
                }
            }
            
        } catch (SQLException e) {
            logger.error("Failed to run matching engine", e);
        }
    }

    @FXML
    private void backToDashboard(ActionEvent event) {
        backToDashboard();
    }

    private void backToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/DashboardView.fxml")
            );
            Parent root = loader.load();
            
            Stage stage = (Stage) formTitleLabel.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            stage.setScene(scene);
            
        } catch (IOException e) {
            logger.error("Failed to return to dashboard", e);
        }
    }

    private void showError(String message) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: #e74c3c;");
        messageLabel.setVisible(true);
    }

    private void showSuccess(String message) {
        messageLabel.setText(message);
        messageLabel.setStyle("-fx-text-fill: #27ae60;");
        messageLabel.setVisible(true);
    }
}

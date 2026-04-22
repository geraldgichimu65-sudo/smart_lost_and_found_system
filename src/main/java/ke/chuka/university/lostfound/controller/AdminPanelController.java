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
import javafx.scene.text.Text;
import javafx.stage.Stage;
import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.data.dao.*;
import ke.chuka.university.lostfound.domain.*;
import ke.chuka.university.lostfound.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the Administrator Panel view.
 * Provides comprehensive administrative functions including:
 * - Item management and oversight
 * - User account management
 * - Ownership verification workflow
 * - System statistics and reporting
 * 
 * This controller implements enterprise-grade patterns with proper
 * separation of concerns, transaction management, and error handling.
 * 
 * @author Senior Java Developer
 * @version 1.0
 * @since 2024
 */
public class AdminPanelController {
    private static final Logger logger = LoggerFactory.getLogger(AdminPanelController.class);

    @FXML private Text totalItemsLabel;
    @FXML private Text totalUsersLabel;
    @FXML private Text pendingVerificationsLabel;
    
    @FXML private TextField searchField;
    @FXML private TableView<ItemRow> itemsTable;
    @FXML private TableColumn<ItemRow, Long> itemIdColumn;
    @FXML private TableColumn<ItemRow, String> itemTypeColumn;
    @FXML private TableColumn<ItemRow, String> itemCategoryColumn;
    @FXML private TableColumn<ItemRow, String> itemDescColumn;
    @FXML private TableColumn<ItemRow, String> itemLocationColumn;
    @FXML private TableColumn<ItemRow, String> itemSubmitterColumn;
    @FXML private TableColumn<ItemRow, String> itemStatusColumn;
    @FXML private TableColumn<ItemRow, String> itemDateColumn;
    
    @FXML private TableView<UserRow> usersTable;
    @FXML private TableColumn<UserRow, Long> userIdColumn;
    @FXML private TableColumn<UserRow, String> userNameColumn;
    @FXML private TableColumn<UserRow, String> userEmailColumn;
    @FXML private TableColumn<UserRow, String> userRoleColumn;
    @FXML private TableColumn<UserRow, String> userStatusColumn;
    @FXML private TableColumn<UserRow, String> userCreatedColumn;
    
    @FXML private TableView<VerificationRow> verificationsTable;
    @FXML private TableColumn<VerificationRow, Long> verificationIdColumn;
    @FXML private TableColumn<VerificationRow, String> verificationClaimantColumn;
    @FXML private TableColumn<VerificationRow, String> verificationItemColumn;
    @FXML private TableColumn<VerificationRow, String> verificationSerialColumn;
    @FXML private TableColumn<VerificationRow, String> verificationDateColumn;
    @FXML private TableColumn<VerificationRow, String> verificationStatusColumn;

    private ItemDAO itemDAO;
    private UserDAO userDAO;
    private VerificationDAO verificationDAO;
    private MatchDAO matchDAO;

    /**
     * Initializes the controller after FXML injection.
     * Sets up DAOs, configures table columns, and loads initial data.
     */
    @FXML
    public void initialize() {
        itemDAO = new ItemDAOImpl(DatabaseManager.getInstance());
        userDAO = new UserDAOImpl(DatabaseManager.getInstance());
        verificationDAO = new VerificationDAOImpl(DatabaseManager.getInstance());
        matchDAO = new MatchDAOImpl(DatabaseManager.getInstance());
        
        setupItemsTable();
        setupUsersTable();
        setupVerificationsTable();
        loadData();
    }

    /**
     * Configures the items table columns with proper cell value factories.
     */
    private void setupItemsTable() {
        itemIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        itemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        itemCategoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        itemDescColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        itemLocationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        itemSubmitterColumn.setCellValueFactory(new PropertyValueFactory<>("submitter"));
        itemStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        itemDateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
    }

    /**
     * Configures the users table columns with proper cell value factories.
     */
    private void setupUsersTable() {
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        userNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        userEmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        userRoleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        userStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        userCreatedColumn.setCellValueFactory(new PropertyValueFactory<>("created"));
    }
    
    /**
     * Configures the verifications table columns with proper cell value factories.
     */
    private void setupVerificationsTable() {
        if (verificationsTable != null) {
            verificationIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
            verificationClaimantColumn.setCellValueFactory(new PropertyValueFactory<>("claimant"));
            verificationItemColumn.setCellValueFactory(new PropertyValueFactory<>("itemDescription"));
            verificationSerialColumn.setCellValueFactory(new PropertyValueFactory<>("serialNumber"));
            verificationDateColumn.setCellValueFactory(new PropertyValueFactory<>("submittedDate"));
            verificationStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        }
    }

    /**
     * Loads all administrative data from the database.
     * Populates items, users, and verification tables with current data.
     * Updates statistics counters.
     */
    private void loadData() {
        try {
            // Load items
            List<Item> items = itemDAO.findAll();
            totalItemsLabel.setText(String.valueOf(items.size()));
            
            ObservableList<ItemRow> itemRows = FXCollections.observableArrayList();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
            
            for (Item item : items) {
                itemRows.add(new ItemRow(
                    item.getId(),
                    item.getType().getDisplayName(),
                    item.getCategory().getDisplayName(),
                    truncate(item.getDescription(), 40),
                    item.getLocationName(),
                    item.getSubmitterName(),
                    item.getStatus().name(),
                    item.getCreatedAt().format(formatter)
                ));
            }
            itemsTable.setItems(itemRows);
            
            // Load users
            List<User> users = userDAO.findAll();
            totalUsersLabel.setText(String.valueOf(users.size()));
            
            ObservableList<UserRow> userRows = FXCollections.observableArrayList();
            
            for (User user : users) {
                userRows.add(new UserRow(
                    user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole().getDisplayName(),
                    user.isActive() ? "Active" : "Inactive",
                    user.getCreatedAt().format(formatter)
                ));
            }
            usersTable.setItems(userRows);
            
            // Load verifications
            List<Verification> verifications = verificationDAO.findByStatus(VerificationStatus.PENDING);
            pendingVerificationsLabel.setText(String.valueOf(verifications.size()));
            
            if (verificationsTable != null) {
                ObservableList<VerificationRow> verificationRows = FXCollections.observableArrayList();
                
                for (Verification verification : verifications) {
                    // Load match details
                    Optional<Match> matchOpt = matchDAO.findById(verification.getMatchId());
                    String itemDesc = "N/A";
                    
                    if (matchOpt.isPresent()) {
                        Match match = matchOpt.get();
                        Optional<Item> itemOpt = itemDAO.findById(match.getLostItemId());
                        if (itemOpt.isPresent()) {
                            Item item = itemOpt.get();
                            itemDesc = item.getCategory().getDisplayName() + " - " + 
                                      truncate(item.getDescription(), 30);
                        }
                    }
                    
                    verificationRows.add(new VerificationRow(
                        verification.getId(),
                        verification.getClaimantName(),
                        itemDesc,
                        verification.getSubmittedSerialNumber() != null ? 
                            verification.getSubmittedSerialNumber() : "N/A",
                        verification.getSubmittedAt().format(formatter),
                        verification.getStatus().getDisplayName()
                    ));
                }
                
                verificationsTable.setItems(verificationRows);
            }
            
        } catch (SQLException e) {
            logger.error("Failed to load admin data", e);
            showError("Failed to load data");
        }
    }

    /**
     * Searches items based on user input query.
     * Filters items by description, category, or location.
     *
     * @param event the action event
     */
    @FXML
    private void searchItems(ActionEvent event) {
        String query = searchField.getText().toLowerCase();
        if (query.isEmpty()) {
            loadData();
            return;
        }
        
        ObservableList<ItemRow> filtered = FXCollections.observableArrayList();
        for (ItemRow row : itemsTable.getItems()) {
            if (row.getDescription().toLowerCase().contains(query) ||
                row.getCategory().toLowerCase().contains(query) ||
                row.getLocation().toLowerCase().contains(query)) {
                filtered.add(row);
            }
        }
        itemsTable.setItems(filtered);
    }

    /**
     * Refreshes all data by reloading from the database.
     *
     * @param event the action event
     */
    @FXML
    private void refreshItems(ActionEvent event) {
        loadData();
    }

    /**
     * Displays detailed information about the selected item.
     *
     * @param event the action event
     */
    @FXML
    private void viewItemDetails(ActionEvent event) {
        ItemRow selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select an item");
            return;
        }
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Item Details");
        alert.setHeaderText("Item #" + selected.getId());
        alert.setContentText(
            "Type: " + selected.getType() + "\n" +
            "Category: " + selected.getCategory() + "\n" +
            "Location: " + selected.getLocation() + "\n" +
            "Submitted by: " + selected.getSubmitter() + "\n" +
            "Status: " + selected.getStatus() + "\n" +
            "Date: " + selected.getDate()
        );
        alert.showAndWait();
    }

    /**
     * Archives the selected item by changing its status to ARCHIVED.
     * Requires confirmation from the administrator.
     *
     * @param event the action event
     */
    @FXML
    private void archiveItem(ActionEvent event) {
        ItemRow selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select an item");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Archive Item");
        confirm.setHeaderText("Archive Item #" + selected.getId() + "?");
        confirm.setContentText("This will change the item status to ARCHIVED.");
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    Item item = itemDAO.findById(selected.getId()).orElseThrow();
                    item.setStatus(ItemStatus.ARCHIVED);
                    itemDAO.update(item);
                    loadData();
                    showInfo("Item archived successfully");
                } catch (SQLException e) {
                    logger.error("Failed to archive item", e);
                    showError("Failed to archive item");
                }
            }
        });
    }

    /**
     * Displays detailed information about the selected user.
     *
     * @param event the action event
     */
    @FXML
    private void viewUserDetails(ActionEvent event) {
        UserRow selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a user");
            return;
        }
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("User Details");
        alert.setHeaderText(selected.getName());
        alert.setContentText(
            "Email: " + selected.getEmail() + "\n" +
            "Role: " + selected.getRole() + "\n" +
            "Status: " + selected.getStatus() + "\n" +
            "Registered: " + selected.getCreated()
        );
        alert.showAndWait();
    }

    /**
     * Approves a pending verification request.
     * Updates the verification status, match status, and item statuses.
     * Marks items as CLAIMED upon approval.
     *
     * @param event the action event
     */
    @FXML
    private void approveVerification(ActionEvent event) {
        VerificationRow selected = verificationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a verification request");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Approve Verification");
        confirm.setHeaderText("Approve ownership claim?");
        confirm.setContentText("Claimant: " + selected.getClaimant() + "\n" +
                              "Item: " + selected.getItemDescription() + "\n\n" +
                              "This will mark the item as CLAIMED.");
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                processVerification(selected.getId(), VerificationStatus.APPROVED, "Approved by admin");
            }
        });
    }
    
    /**
     * Rejects a pending verification request.
     * Prompts administrator for rejection reason.
     *
     * @param event the action event
     */
    @FXML
    private void rejectVerification(ActionEvent event) {
        VerificationRow selected = verificationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a verification request");
            return;
        }
        
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reject Verification");
        dialog.setHeaderText("Reject ownership claim for " + selected.getClaimant());
        dialog.setContentText("Reason for rejection:");
        
        dialog.showAndWait().ifPresent(reason -> {
            if (!reason.trim().isEmpty()) {
                processVerification(selected.getId(), VerificationStatus.REJECTED, reason);
            }
        });
    }
    
    /**
     * Displays comprehensive details about a verification request.
     * Shows claimant information, submitted evidence, match details,
     * and both lost and found item information.
     *
     * @param event the action event
     */
    @FXML
    private void viewVerificationDetails(ActionEvent event) {
        VerificationRow selected = verificationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Please select a verification request");
            return;
        }
        
        try {
            Optional<Verification> verificationOpt = verificationDAO.findById(selected.getId());
            if (verificationOpt.isEmpty()) {
                showError("Verification not found");
                return;
            }
            
            Verification verification = verificationOpt.get();
            Optional<Match> matchOpt = matchDAO.findById(verification.getMatchId());
            
            StringBuilder details = new StringBuilder();
            details.append("Claimant: ").append(verification.getClaimantName()).append("\n");
            details.append("Submitted: ").append(verification.getSubmittedAt()
                .format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"))).append("\n\n");
            
            // Show verification answers
            if (verification.getVerificationNotes() != null && !verification.getVerificationNotes().isEmpty()) {
                details.append("=== VERIFICATION ANSWERS ===\n");
                details.append(verification.getVerificationNotes()).append("\n\n");
            }
            
            if (verification.getSubmittedSerialNumber() != null) {
                details.append("Serial Number: ").append(verification.getSubmittedSerialNumber()).append("\n");
            }
            if (verification.getSubmittedMarkings() != null) {
                details.append("Markings: ").append(verification.getSubmittedMarkings()).append("\n");
            }
            
            if (matchOpt.isPresent()) {
                Match match = matchOpt.get();
                details.append("\nMatch Score: ").append(match.getPercentageScore()).append("%\n");
                
                Optional<Item> lostItemOpt = itemDAO.findById(match.getLostItemId());
                Optional<Item> foundItemOpt = itemDAO.findById(match.getFoundItemId());
                
                if (lostItemOpt.isPresent()) {
                    Item lostItem = lostItemOpt.get();
                    details.append("\nLost Item:\n");
                    details.append("  Category: ").append(lostItem.getCategory().getDisplayName()).append("\n");
                    details.append("  Description: ").append(lostItem.getDescription()).append("\n");
                    if (lostItem.getSerialNumber() != null) {
                        details.append("  Serial: ").append(lostItem.getSerialNumber()).append("\n");
                    }
                }
                
                if (foundItemOpt.isPresent()) {
                    Item foundItem = foundItemOpt.get();
                    details.append("\nFound Item:\n");
                    details.append("  Category: ").append(foundItem.getCategory().getDisplayName()).append("\n");
                    details.append("  Description: ").append(foundItem.getDescription()).append("\n");
                    details.append("  Location: ").append(foundItem.getLocationName()).append("\n");
                }
            }
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Verification Details");
            alert.setHeaderText("Verification Request #" + verification.getId());
            alert.setContentText(details.toString());
            alert.getDialogPane().setPrefWidth(600);
            alert.getDialogPane().setPrefHeight(500);
            alert.showAndWait();
            
        } catch (SQLException e) {
            logger.error("Failed to load verification details", e);
            showError("Failed to load details");
        }
    }
    
    /**
     * Processes a verification request with the given status and notes.
     * Handles the complete workflow including:
     * - Updating verification record
     * - Updating match status
     * - Updating item statuses (if approved)
     * - Logging the action
     *
     * @param verificationId the verification ID to process
     * @param status the new verification status
     * @param notes administrator notes/reason
     */
    private void processVerification(Long verificationId, VerificationStatus status, String notes) {
        try {
            Verification verification = verificationDAO.findById(verificationId).orElseThrow();
            verification.setStatus(status);
            verification.setReviewedBy(SessionManager.getInstance().getCurrentUser().getId());
            verification.setReviewerName(SessionManager.getInstance().getCurrentUser().getFullName());
            verification.setReviewNotes(notes);
            verification.setReviewedAt(LocalDateTime.now());
            
            verificationDAO.update(verification);
            
            // Update match status
            Optional<Match> matchOpt = matchDAO.findById(verification.getMatchId());
            if (matchOpt.isPresent()) {
                Match match = matchOpt.get();
                if (status == VerificationStatus.APPROVED) {
                    match.setStatus(MatchStatus.VERIFIED);
                    
                    // Update item statuses
                    Optional<Item> lostItemOpt = itemDAO.findById(match.getLostItemId());
                    Optional<Item> foundItemOpt = itemDAO.findById(match.getFoundItemId());
                    
                    if (lostItemOpt.isPresent()) {
                        Item lostItem = lostItemOpt.get();
                        lostItem.setStatus(ItemStatus.CLAIMED);
                        itemDAO.update(lostItem);
                    }
                    
                    if (foundItemOpt.isPresent()) {
                        Item foundItem = foundItemOpt.get();
                        foundItem.setStatus(ItemStatus.CLAIMED);
                        itemDAO.update(foundItem);
                    }
                } else {
                    match.setStatus(MatchStatus.REJECTED);
                }
                matchDAO.update(match);
            }
            
            loadData();
            showInfo("Verification " + status.getDisplayName().toLowerCase());
            
            logger.info("Verification {} processed: {}", verificationId, status);
            
        } catch (SQLException e) {
            logger.error("Failed to process verification", e);
            showError("Failed to process verification");
        }
    }
    
    /**
     * Navigates back to the main dashboard.
     *
     * @param event the action event
     */
    @FXML
    private void backToDashboard(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/DashboardView.fxml")
            );
            Parent root = loader.load();
            
            Stage stage = (Stage) totalItemsLabel.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            stage.setScene(scene);
            
        } catch (IOException e) {
            logger.error("Failed to return to dashboard", e);
        }
    }

    /**
     * Displays an error alert to the user.
     *
     * @param message the error message to display
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Displays a success/information alert to the user.
     *
     * @param message the information message to display
     */
    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Truncates text to specified length with ellipsis.
     *
     * @param text the text to truncate
     * @param length maximum length
     * @return truncated text with ellipsis if needed
     */
    private String truncate(String text, int length) {
        if (text == null) return "";
        return text.length() > length ? text.substring(0, length) + "..." : text;
    }

    /**
     * Data Transfer Object for item table rows.
     * Provides a simplified view of Item entities for table display.
     */
    public static class ItemRow {
        private final Long id;
        private final String type, category, description, location, submitter, status, date;

        public ItemRow(Long id, String type, String category, String description, 
                      String location, String submitter, String status, String date) {
            this.id = id;
            this.type = type;
            this.category = category;
            this.description = description;
            this.location = location;
            this.submitter = submitter;
            this.status = status;
            this.date = date;
        }

        public Long getId() { return id; }
        public String getType() { return type; }
        public String getCategory() { return category; }
        public String getDescription() { return description; }
        public String getLocation() { return location; }
        public String getSubmitter() { return submitter; }
        public String getStatus() { return status; }
        public String getDate() { return date; }
    }

    /**
     * Data Transfer Object for user table rows.
     * Provides a simplified view of User entities for table display.
     */
    public static class UserRow {
        private final Long id;
        private final String name, email, role, status, created;

        public UserRow(Long id, String name, String email, String role, String status, String created) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
            this.status = status;
            this.created = created;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
        public String getStatus() { return status; }
        public String getCreated() { return created; }
    }
    
    /**
     * Data Transfer Object for verification table rows.
     * Provides a simplified view of Verification entities for table display.
     */
    public static class VerificationRow {
        private final Long id;
        private final String claimant, itemDescription, serialNumber, submittedDate, status;

        public VerificationRow(Long id, String claimant, String itemDescription, 
                              String serialNumber, String submittedDate, String status) {
            this.id = id;
            this.claimant = claimant;
            this.itemDescription = itemDescription;
            this.serialNumber = serialNumber;
            this.submittedDate = submittedDate;
            this.status = status;
        }

        public Long getId() { return id; }
        public String getClaimant() { return claimant; }
        public String getItemDescription() { return itemDescription; }
        public String getSerialNumber() { return serialNumber; }
        public String getSubmittedDate() { return submittedDate; }
        public String getStatus() { return status; }
    }
}

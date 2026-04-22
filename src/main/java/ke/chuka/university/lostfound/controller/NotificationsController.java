package ke.chuka.university.lostfound.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.data.dao.*;
import ke.chuka.university.lostfound.domain.*;
import ke.chuka.university.lostfound.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the notifications view.
 * Displays matches and allows users to claim items.
 */
public class NotificationsController {
    private static final Logger logger = LoggerFactory.getLogger(NotificationsController.class);

    @FXML private VBox notificationsContainer;

    private MatchDAO matchDAO;
    private ItemDAO itemDAO;
    private VerificationDAO verificationDAO;

    @FXML
    public void initialize() {
        matchDAO = new MatchDAOImpl(DatabaseManager.getInstance());
        itemDAO = new ItemDAOImpl(DatabaseManager.getInstance());
        verificationDAO = new VerificationDAOImpl(DatabaseManager.getInstance());
        
        loadNotifications();
    }

    private void loadNotifications() {
        try {
            Long userId = SessionManager.getInstance().getCurrentUser().getId();
            List<Match> matches = matchDAO.findByUserId(userId);
            
            if (matches.isEmpty()) {
                showEmptyState();
            } else {
                for (Match match : matches) {
                    notificationsContainer.getChildren().add(createNotificationCard(match));
                }
            }
            
        } catch (SQLException e) {
            logger.error("Failed to load notifications", e);
            showError("Failed to load notifications");
        }
    }

    private VBox createNotificationCard(Match match) throws SQLException {
        VBox card = new VBox(15);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(20));
        card.setMaxWidth(900);
        
        // Get items
        Optional<Item> lostItemOpt = itemDAO.findById(match.getLostItemId());
        Optional<Item> foundItemOpt = itemDAO.findById(match.getFoundItemId());
        
        if (lostItemOpt.isEmpty() || foundItemOpt.isEmpty()) {
            return card; // Skip if items not found
        }
        
        Item lostItem = lostItemOpt.get();
        Item foundItem = foundItemOpt.get();
        
        // Determine which item belongs to current user
        Long userId = SessionManager.getInstance().getCurrentUser().getId();
        boolean userOwnsLost = lostItem.getSubmittedBy().equals(userId);
        Item userItem = userOwnsLost ? lostItem : foundItem;
        Item matchedItem = userOwnsLost ? foundItem : lostItem;
        
        // Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Text icon = new Text("🎯");
        icon.setStyle("-fx-font-size: 32px;");
        
        VBox titleBox = new VBox(5);
        Text title = new Text("Match Found!");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: #2c3e50;");
        
        Text subtitle = new Text(String.format("%.0f%% match confidence", match.getCompositeSimilarityScore() * 100));
        subtitle.setStyle("-fx-font-size: 14px; -fx-fill: #7f8c8d;");
        
        titleBox.getChildren().addAll(title, subtitle);
        header.getChildren().addAll(icon, titleBox);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().add(spacer);
        
        // Status badge
        Label statusBadge = new Label(match.getStatus().name());
        statusBadge.getStyleClass().add("status-" + match.getStatus().name().toLowerCase());
        header.getChildren().add(statusBadge);
        
        // Separator
        Separator sep1 = new Separator();
        
        // Item details
        GridPane details = new GridPane();
        details.setHgap(20);
        details.setVgap(10);
        
        // Your item
        Label yourLabel = new Label("Your Item:");
        yourLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        details.add(yourLabel, 0, 0);
        
        Text yourDesc = new Text(String.format("%s - %s %s\n%s\nLocation: %s",
            userItem.getType().getDisplayName(),
            userItem.getCategory().getDisplayName(),
            userItem.getBrandModel() != null ? userItem.getBrandModel() : "",
            userItem.getDescription(),
            userItem.getLocationName()
        ));
        yourDesc.setStyle("-fx-font-size: 13px;");
        details.add(yourDesc, 1, 0);
        
        // Matched item
        Label matchLabel = new Label("Matched Item:");
        matchLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        details.add(matchLabel, 0, 1);
        
        Text matchDesc = new Text(String.format("%s - %s %s\n%s\nLocation: %s",
            matchedItem.getType().getDisplayName(),
            matchedItem.getCategory().getDisplayName(),
            matchedItem.getBrandModel() != null ? matchedItem.getBrandModel() : "",
            matchedItem.getDescription(),
            matchedItem.getLocationName()
        ));
        matchDesc.setStyle("-fx-font-size: 13px;");
        details.add(matchDesc, 1, 1);
        
        // Match date
        Label dateLabel = new Label("Matched:");
        dateLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        details.add(dateLabel, 0, 2);
        
        Text dateText = new Text(match.getMatchedAt().format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
        dateText.setStyle("-fx-font-size: 13px;");
        details.add(dateText, 1, 2);
        
        Separator sep2 = new Separator();
        
        // Action buttons
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_RIGHT);
        
        if (match.getStatus() == MatchStatus.PENDING) {
            Button claimButton = new Button("Claim This Item");
            claimButton.getStyleClass().add("success-button");
            claimButton.setOnAction(e -> handleClaimItem(match, userItem, matchedItem));
            actions.getChildren().add(claimButton);
            
            Button dismissButton = new Button("Not My Item");
            dismissButton.getStyleClass().add("secondary-button");
            dismissButton.setOnAction(e -> handleDismissMatch(match));
            actions.getChildren().add(dismissButton);
        } else if (match.getStatus() == MatchStatus.CLAIMED) {
            // Check verification status
            try {
                List<Verification> verifications = verificationDAO.findByMatchId(match.getId());
                if (!verifications.isEmpty()) {
                    Verification verification = verifications.get(0);
                    Label statusLabel = new Label();
                    
                    switch (verification.getStatus()) {
                        case PENDING:
                            statusLabel.setText("⏳ Verification Pending - Awaiting admin approval");
                            statusLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                            break;
                        case APPROVED:
                            statusLabel.setText("✅ Claim Approved - Contact admin to collect item");
                            statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                            break;
                        case REJECTED:
                            statusLabel.setText("❌ Claim Rejected - " + 
                                (verification.getReviewNotes() != null ? verification.getReviewNotes() : ""));
                            statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                            break;
                    }
                    actions.getChildren().add(statusLabel);
                }
            } catch (SQLException ex) {
                logger.error("Failed to load verification status", ex);
            }
        }
        
        card.getChildren().addAll(header, sep1, details, sep2, actions);
        return card;
    }

    private void handleClaimItem(Match match, Item userItem, Item matchedItem) {
        // Show verification dialog
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Claim Item Verification");
        dialog.setHeaderText("Please answer these questions to verify ownership");
        
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        
        // Question 1: Additional description
        Label q1Label = new Label("Provide additional details about the item\n(color, brand, unique features):");
        q1Label.setWrapText(true);
        TextArea q1Answer = new TextArea();
        q1Answer.setPrefRowCount(3);
        q1Answer.setPromptText("E.g., Black iPhone with cracked screen, Apple logo case");
        
        // Question 2: Location details
        Label q2Label = new Label("Where exactly did you lose/find it?");
        TextField q2Answer = new TextField();
        q2Answer.setPromptText("E.g., Near the library entrance, 2nd floor");
        
        // Question 3: Time details
        Label q3Label = new Label("What time approximately?");
        TextField q3Answer = new TextField();
        q3Answer.setPromptText("E.g., Around 2:00 PM, Morning hours");
        
        // Question 4: Serial/ID
        Label q4Label = new Label("Serial number or unique identifier (if any):");
        TextField q4Answer = new TextField();
        q4Answer.setPromptText("E.g., IMEI, Student ID number");
        
        grid.add(q1Label, 0, 0);
        grid.add(q1Answer, 0, 1);
        grid.add(q2Label, 0, 2);
        grid.add(q2Answer, 0, 3);
        grid.add(q3Label, 0, 4);
        grid.add(q3Answer, 0, 5);
        grid.add(q4Label, 0, 6);
        grid.add(q4Answer, 0, 7);
        
        dialogPane.setContent(grid);
        
        Optional<ButtonType> result = dialog.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Validate answers
            if (q1Answer.getText().trim().isEmpty() || q2Answer.getText().trim().isEmpty()) {
                showError("Please answer at least the first two questions");
                return;
            }
            
            // Create verification request
            try {
                // Update match status
                match.setStatus(MatchStatus.CLAIMED);
                matchDAO.update(match);
                
                // Create verification record
                Verification verification = new Verification();
                verification.setMatchId(match.getId());
                verification.setClaimantId(SessionManager.getInstance().getCurrentUser().getId());
                verification.setClaimantName(SessionManager.getInstance().getCurrentUser().getFullName());
                verification.setStatus(VerificationStatus.PENDING);
                
                // Store answers as verification notes
                String answers = String.format(
                    "Q1 (Details): %s\nQ2 (Location): %s\nQ3 (Time): %s\nQ4 (Serial/ID): %s",
                    q1Answer.getText().trim(),
                    q2Answer.getText().trim(),
                    q3Answer.getText().trim(),
                    q4Answer.getText().trim()
                );
                verification.setVerificationNotes(answers);
                
                verificationDAO.save(verification);
                
                showSuccess("Claim submitted! Awaiting admin approval.");
                
                // Reload notifications
                notificationsContainer.getChildren().clear();
                loadNotifications();
                
            } catch (SQLException e) {
                logger.error("Failed to create verification request", e);
                showError("Failed to submit claim");
            }
        }
    }

    private void handleDismissMatch(Match match) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Dismiss Match");
        alert.setHeaderText("Are you sure this is not your item?");
        alert.setContentText("This match will be marked as dismissed.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                match.setStatus(MatchStatus.DISMISSED);
                matchDAO.update(match);
                
                // Reload notifications
                notificationsContainer.getChildren().clear();
                loadNotifications();
                
            } catch (SQLException e) {
                logger.error("Failed to dismiss match", e);
                showError("Failed to dismiss match");
            }
        }
    }

    private void showEmptyState() {
        VBox emptyState = new VBox(20);
        emptyState.setAlignment(Pos.CENTER);
        emptyState.setPadding(new Insets(50));
        
        Text icon = new Text("🔔");
        icon.setStyle("-fx-font-size: 64px;");
        
        Text message = new Text("No notifications yet");
        message.setStyle("-fx-font-size: 18px; -fx-fill: #7f8c8d;");
        
        Text hint = new Text("When items are matched, you'll see notifications here");
        hint.setStyle("-fx-font-size: 14px; -fx-fill: #95a5a6;");
        
        emptyState.getChildren().addAll(icon, message, hint);
        notificationsContainer.getChildren().add(emptyState);
    }

    @FXML
    private void backToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/DashboardView.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) notificationsContainer.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            stage.setScene(scene);
            
        } catch (IOException e) {
            logger.error("Failed to load dashboard", e);
            showError("Failed to return to dashboard");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

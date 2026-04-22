package ke.chuka.university.lostfound.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.data.dao.*;
import ke.chuka.university.lostfound.domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

/**
 * Controller for System Overview view.
 * 
 * @author Senior Java Developer
 * @version 1.0
 */
public class SystemOverviewController {
    private static final Logger logger = LoggerFactory.getLogger(SystemOverviewController.class);
    
    @FXML private Label totalItemsLabel;
    @FXML private Label lostItemsLabel;
    @FXML private Label foundItemsLabel;
    @FXML private Label activeItemsLabel;
    @FXML private Label matchedItemsLabel;
    @FXML private Label claimedItemsLabel;
    
    @FXML private Label totalMatchesLabel;
    @FXML private Label pendingMatchesLabel;
    @FXML private Label claimedMatchesLabel;
    @FXML private Label verifiedMatchesLabel;
    
    @FXML private Label totalVerificationsLabel;
    @FXML private Label pendingVerificationsLabel;
    @FXML private Label approvedVerificationsLabel;
    @FXML private Label rejectedVerificationsLabel;
    
    @FXML private Label successRateLabel;
    
    private final ItemDAO itemDAO;
    private final MatchDAO matchDAO;
    private final VerificationDAO verificationDAO;
    
    public SystemOverviewController() {
        DatabaseManager dbManager = DatabaseManager.getInstance();
        this.itemDAO = new ItemDAOImpl(dbManager);
        this.matchDAO = new MatchDAOImpl(dbManager);
        this.verificationDAO = new VerificationDAOImpl(dbManager);
    }
    
    @FXML
    public void initialize() {
        loadStatistics();
    }
    
    private void loadStatistics() {
        try {
            // Get all data
            List<Item> allItems = itemDAO.findAll();
            List<Match> allMatches = matchDAO.findAll();
            List<Verification> allVerifications = verificationDAO.findAll();
            
            // Items statistics
            long totalItems = allItems.size();
            long lostItems = allItems.stream().filter(i -> i.getType() == ItemType.LOST).count();
            long foundItems = allItems.stream().filter(i -> i.getType() == ItemType.FOUND).count();
            long activeItems = allItems.stream().filter(i -> i.getStatus() == ItemStatus.ACTIVE).count();
            long matchedItems = allItems.stream().filter(i -> i.getStatus() == ItemStatus.MATCHED).count();
            long claimedItems = allItems.stream().filter(i -> i.getStatus() == ItemStatus.CLAIMED).count();
            
            totalItemsLabel.setText(String.valueOf(totalItems));
            lostItemsLabel.setText(String.valueOf(lostItems));
            foundItemsLabel.setText(String.valueOf(foundItems));
            activeItemsLabel.setText(String.valueOf(activeItems));
            matchedItemsLabel.setText(String.valueOf(matchedItems));
            claimedItemsLabel.setText(String.valueOf(claimedItems));
            
            // Matches statistics
            long totalMatches = allMatches.size();
            long pendingMatches = allMatches.stream().filter(m -> m.getStatus() == MatchStatus.PENDING).count();
            long claimedMatches = allMatches.stream().filter(m -> m.getStatus() == MatchStatus.CLAIMED).count();
            long verifiedMatches = allMatches.stream().filter(m -> m.getStatus() == MatchStatus.VERIFIED).count();
            
            totalMatchesLabel.setText(String.valueOf(totalMatches));
            pendingMatchesLabel.setText(String.valueOf(pendingMatches));
            claimedMatchesLabel.setText(String.valueOf(claimedMatches));
            verifiedMatchesLabel.setText(String.valueOf(verifiedMatches));
            
            // Verifications statistics
            long totalVerifications = allVerifications.size();
            long pendingVerifications = allVerifications.stream().filter(v -> v.getStatus() == VerificationStatus.PENDING).count();
            long approvedVerifications = allVerifications.stream().filter(v -> v.getStatus() == VerificationStatus.APPROVED).count();
            long rejectedVerifications = allVerifications.stream().filter(v -> v.getStatus() == VerificationStatus.REJECTED).count();
            
            totalVerificationsLabel.setText(String.valueOf(totalVerifications));
            pendingVerificationsLabel.setText(String.valueOf(pendingVerifications));
            approvedVerificationsLabel.setText(String.valueOf(approvedVerifications));
            rejectedVerificationsLabel.setText(String.valueOf(rejectedVerifications));
            
            // Success rate
            if (totalMatches > 0) {
                double successRate = (double) verifiedMatches / totalMatches * 100;
                successRateLabel.setText(String.format("%.1f%%", successRate));
            } else {
                successRateLabel.setText("0.0%");
            }
            
        } catch (SQLException e) {
            logger.error("Failed to load statistics", e);
            showError();
        }
    }
    
    private void showError() {
        totalItemsLabel.setText("Error");
        successRateLabel.setText("Error");
    }
    
    @FXML
    private void refreshData() {
        loadStatistics();
    }
    
    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/DashboardView.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) totalItemsLabel.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            stage.setScene(scene);
            
        } catch (Exception e) {
            logger.error("Failed to navigate back", e);
        }
    }
}

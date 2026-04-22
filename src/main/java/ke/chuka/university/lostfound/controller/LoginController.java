package ke.chuka.university.lostfound.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ke.chuka.university.lostfound.LostFoundApplication;
import ke.chuka.university.lostfound.data.DatabaseManager;
import ke.chuka.university.lostfound.data.dao.UserDAO;
import ke.chuka.university.lostfound.data.dao.UserDAOImpl;
import ke.chuka.university.lostfound.domain.User;
import ke.chuka.university.lostfound.domain.UserRole;
import ke.chuka.university.lostfound.service.SecurityService;
import ke.chuka.university.lostfound.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Controller for login and registration functionality.
 */
public class LoginController {
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @FXML private VBox loginForm;
    @FXML private VBox registerForm;
    
    // Login fields
    @FXML private TextField loginEmailField;
    @FXML private PasswordField loginPasswordField;
    @FXML private Label loginErrorLabel;

    // Register fields
    @FXML private TextField registerNameField;
    @FXML private TextField registerEmailField;
    @FXML private TextField registerPhoneField;
    @FXML private PasswordField registerPasswordField;
    @FXML private PasswordField registerConfirmPasswordField;
    @FXML private Label registerErrorLabel;

    private UserDAO userDAO;
    private SecurityService securityService;

    @FXML
    public void initialize() {
        userDAO = new UserDAOImpl(DatabaseManager.getInstance());
        securityService = LostFoundApplication.getServiceRegistry().getSecurityService();
        
        // Add enter key handlers
        loginPasswordField.setOnAction(e -> handleLogin(null));
        registerConfirmPasswordField.setOnAction(e -> handleRegister(null));
        
        // Show login form by default
        showLoginForm();
    }
    
    private void showLoginForm() {
        loginForm.setVisible(true);
        loginForm.setManaged(true);
        registerForm.setVisible(false);
        registerForm.setManaged(false);
    }
    
    private void showRegisterForm() {
        loginForm.setVisible(false);
        loginForm.setManaged(false);
        registerForm.setVisible(true);
        registerForm.setManaged(true);
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String email = loginEmailField.getText().trim();
        String password = loginPasswordField.getText();

        // Validation
        if (email.isEmpty() || password.isEmpty()) {
            showLoginError("Please enter both email and password");
            return;
        }

        try {
            Optional<User> userOpt = userDAO.findByEmail(email);
            
            if (userOpt.isEmpty()) {
                showLoginError("Invalid email or password");
                return;
            }

            User user = userOpt.get();

            if (!user.isActive()) {
                showLoginError("Account is inactive. Please contact administrator");
                return;
            }

            // Verify password
            boolean passwordValid = securityService.verifyPassword(
                password, 
                user.getPasswordHash(), 
                user.getSalt()
            );

            if (!passwordValid) {
                showLoginError("Invalid email or password");
                return;
            }

            // Update last login
            user.setLastLoginAt(LocalDateTime.now());
            userDAO.update(user);

            // Set session
            SessionManager.getInstance().setCurrentUser(user);

            logger.info("User logged in: {}", user.getEmail());

            // Navigate to dashboard
            navigateToDashboard();

        } catch (SQLException e) {
            logger.error("Login error", e);
            showLoginError("An error occurred. Please try again");
        }
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        String name = registerNameField.getText().trim();
        String email = registerEmailField.getText().trim();
        String phone = registerPhoneField.getText().trim();
        String password = registerPasswordField.getText();
        String confirmPassword = registerConfirmPasswordField.getText();

        // Validation
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showRegisterError("Please fill in all required fields");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            showRegisterError("Please enter a valid email address");
            return;
        }

        if (password.length() < 6) {
            showRegisterError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showRegisterError("Passwords do not match");
            return;
        }

        try {
            // Check if email exists
            if (userDAO.emailExists(email)) {
                showRegisterError("Email already registered");
                return;
            }

            // Create user
            User user = new User();
            user.setFullName(name);
            user.setEmail(email);
            user.setPhoneNumber(phone);
            user.setRole(UserRole.STUDENT);

            // Hash password
            String salt = securityService.generateSalt();
            String passwordHash = securityService.hashPassword(password, salt);
            user.setSalt(salt);
            user.setPasswordHash(passwordHash);

            // Save to database
            userDAO.save(user);

            logger.info("New user registered: {}", email);

            // Clear fields
            clearRegisterFields();

            // Show success and switch to login
            showRegisterError("Registration successful! Please login");
            registerErrorLabel.setStyle("-fx-text-fill: #27ae60;");
            
            // Switch to login form after 2 seconds
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    javafx.application.Platform.runLater(() -> {
                        showLoginForm();
                        registerErrorLabel.setVisible(false);
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();

        } catch (SQLException e) {
            logger.error("Registration error", e);
            showRegisterError("An error occurred. Please try again");
        }
    }

    @FXML
    private void switchToRegister(ActionEvent event) {
        showRegisterForm();
        clearLoginFields();
    }

    @FXML
    private void switchToLogin(ActionEvent event) {
        showLoginForm();
        clearRegisterFields();
    }

    private void showLoginError(String message) {
        loginErrorLabel.setText(message);
        loginErrorLabel.setVisible(true);
    }

    private void showRegisterError(String message) {
        registerErrorLabel.setText(message);
        registerErrorLabel.setVisible(true);
        registerErrorLabel.setStyle("-fx-text-fill: #e74c3c;");
    }

    private void clearLoginFields() {
        loginEmailField.clear();
        loginPasswordField.clear();
        loginErrorLabel.setVisible(false);
    }

    private void clearRegisterFields() {
        registerNameField.clear();
        registerEmailField.clear();
        registerPhoneField.clear();
        registerPasswordField.clear();
        registerConfirmPasswordField.clear();
        registerErrorLabel.setVisible(false);
    }

    private void navigateToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/DashboardView.fxml")
            );
            Parent root = loader.load();
            
            Stage stage = (Stage) loginEmailField.getScene().getWindow();
            Scene scene = new Scene(root, 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/css/application.css").toExternalForm());
            stage.setScene(scene);
            stage.setResizable(true);
            stage.setMinWidth(1000);
            stage.setMinHeight(700);
            stage.centerOnScreen();
            
        } catch (IOException e) {
            logger.error("Failed to load dashboard", e);
            showLoginError("Failed to load dashboard");
        }
    }
}

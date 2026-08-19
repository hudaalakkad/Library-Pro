package LibaryFX;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginFinalProjectController implements Initializable {

    @FXML
    private Button login_btn;
    @FXML
    private Button logout_btn;
    @FXML
    private Button forg_btn;
    @FXML
    private Button account_btn;
    @FXML
    private TextField user_txt;
    @FXML
    private TextField pass_txt;
    @FXML
    private Label userName;
    @FXML
    private Label passWord;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    @FXML
    private void loginPag(ActionEvent event) {
        String userNameInput = user_txt.getText().trim();
        String passWordInput = pass_txt.getText().trim();

        if (userNameInput.isEmpty() || passWordInput.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validation WARNING");
            alert.setHeaderText("Validation Warning");
            alert.setContentText("Please fill in all fields!");
            alert.showAndWait();
            return;
        }

        String role = "";    
        boolean loginSuccess = false;

        if (userNameInput.equals("admin") && passWordInput.equals("2005")) {
            System.out.println("Access Granted: System Administrator logged in..");
            role = "admin";
            loginSuccess = true;
        }
        else {
            boolean userExists = validateLoginFromDB(userNameInput, passWordInput);
            if (userExists) {
                System.out.println("Access Granted: Regular User logged in");
                role = "user";
                loginSuccess = true;
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Login Error");
                alert.setHeaderText(null);
                alert.setContentText("Invalid username or password!");
                alert.showAndWait();
            }
        }

        if (loginSuccess) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("Final project liabray21.fxml"));
                Parent root = loader.load();

                FinalProjectLiabray2Controller mainController = loader.getController();
                mainController.setPermissions(role);  

                Stage s = new Stage();
                s.setScene(new Scene(root));
                s.show();

                Stage currentStage = (Stage) login_btn.getScene().getWindow();
                currentStage.close();

            } catch (IOException e) {
                System.out.println("Error loading interface: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleForgotPassword(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("change Passwoard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) forg_btn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.out.println("Error loading password recovery page: " + e.getMessage());
        }
    }

    @FXML
    private void handleSignUp(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("new account.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) account_btn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            System.out.println("Error loading sign up page: " + e.getMessage());
        }
    }

    private boolean validateLoginFromDB(String user, String pass) {
        boolean isValid = false;
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = ProjectFX.getConnection(); PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, user);
            stmt.setString(2, pass);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    isValid = true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Database login validation error: " + e.getMessage());
        }
        return isValid;
    }
}

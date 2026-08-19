package LibaryFX;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.sql.Connection;
import java.sql.PreparedStatement;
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
import javafx.scene.control.TextArea;    
import javafx.stage.Stage;

public class ChangePasswoardController implements Initializable {

    @FXML
    private Label curr_lbl;
    @FXML
    private Label new_lbl;
    @FXML
    private Label conf_lbl;
    @FXML
    private Button changebtn;
    
    @FXML
    private TextField user_txt; 
    
    @FXML   
    private TextField curr_txt;
    
    @FXML
    private TextField new_txt; 
    
    @FXML 
    private TextField conf_txt;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }    

    @FXML 
    private void handleChangePasswoard(ActionEvent event) {
        String usernameInput = user_txt.getText().trim();
        String currentPassword = curr_txt.getText().trim();
        String newPassword = new_txt.getText().trim();
        String confirmNewPassword = conf_txt.getText().trim(); 
        
        if (usernameInput.isEmpty() || currentPassword.isEmpty() || newPassword.isEmpty() || confirmNewPassword.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please fill in all fields!");
            alert.showAndWait();
            return;
        }

        if (!newPassword.equals(confirmNewPassword)) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("New passwords do not match!");
            alert.showAndWait();
            return;
        }

        if (updatePasswordInDB(usernameInput, currentPassword, newPassword)) {
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Password changed successfully! Redirecting to login...");
            alert.showAndWait();

            try {
                Parent root = FXMLLoader.load(getClass().getResource("login page final2.fxml"));
                Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Login");
                stage.show();
            } catch (IOException e) {
                System.out.println("Error: Could not load the login window. " + e.getMessage());
                e.printStackTrace();
            }
            
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Username or Current password is incorrect!");
            alert.showAndWait();
        }
    }

    private boolean updatePasswordInDB(String username, String currentPass, String newPass) {
        boolean isUpdated = false;
        String updateQuery = "UPDATE users SET password = ? WHERE username = ? AND password = ?";
        
        try (Connection conn = ProjectFX.getConnection();
             PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
            
            updateStmt.setString(1, newPass);
            updateStmt.setString(2, username);
            updateStmt.setString(3, currentPass);
            
            int rowsAffected = updateStmt.executeUpdate();
            if (rowsAffected > 0) {
                isUpdated = true;   
            }
            
        } catch (SQLException e) {
            System.out.println("Database error during password change: " + e.getMessage());
        }
        
        return isUpdated;
    }
}
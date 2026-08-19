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

public class NewAccountController implements Initializable {

    @FXML
    private Label user_lbl;
    @FXML
    private Label pas_lbl;
    @FXML
    private Label con_lbl;
    @FXML
    private Button account_btn;
    @FXML
    private TextField user_txt;
    @FXML
    private TextField pas_txt;
    @FXML
    private TextField con_txt;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    @FXML
    private void handleCreateAccont(ActionEvent event) {
        String userName = user_txt.getText().trim();
        String passWord = pas_txt.getText().trim();
        String confirmPass = con_txt.getText().trim();

        if (userName.isEmpty() || passWord.isEmpty() || confirmPass.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validation Warning");
            alert.setHeaderText(null);
            alert.setContentText("Please fill in all fields!");
            alert.showAndWait();
            return;
        }

        if (!passWord.equals(confirmPass)) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Passwords do not match!");
            alert.showAndWait();
            return; 
        }

        boolean isSaved = registerNewUserInDB(userName, passWord);

        if (isSaved) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText(null);
            alert.setContentText("Account created successfully! You will be redirected to the login page.");
            alert.showAndWait();

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("login page final2.fxml"));
                Parent root = loader.load();

                Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.setTitle("Login");
                stage.show();

            } catch (IOException e) {
                System.out.println("Error: Could not load the login window.");
                e.printStackTrace();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Registration Failed");
            alert.setHeaderText(null);
            alert.setContentText("Username already exists or database error occurred!");
            alert.showAndWait();
        }
    }

    private boolean registerNewUserInDB(String user, String pass) {
        boolean success = false;
        
        String checkQuery = "SELECT username FROM users WHERE username = ?";
        String insertQuery = "INSERT INTO users (username, password) VALUES (?, ?)";
        
        try (Connection conn = ProjectFX.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
            
            checkStmt.setString(1, user);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    return false; 
                }
            }
            
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setString(1, user);
                insertStmt.setString(2, pass);
                
                int rows = insertStmt.executeUpdate();
                if (rows > 0) {
                    success = true;
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Database error during registration: " + e.getMessage());
        }
        
        return success;
    }
}

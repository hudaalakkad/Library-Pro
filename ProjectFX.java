package LibaryFX;

import java.io.IOException;
import java.sql.Connection;
import java.sql.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

  

    public class ProjectFX extends javafx.application.Application {

        public static void main(String[] args) {
            launch(args);
        }

        public static Connection getConnection() throws SQLException {
            String url = "jdbc:mysql://localhost:3306/library_db";
            String user = "root";
            String password = "";
            return DriverManager.getConnection(url, user, password);

        }

        @Override
        public void start(Stage stage) {
            try {

                Parent root = FXMLLoader.load(getClass().getResource("/LibaryFX/login page final2.fxml"));
                Scene scene = new Scene(root);
                stage.setTitle("Library Management System");
                stage.setScene(scene);
                stage.centerOnScreen();
                stage.setTitle("Library Pro");
                stage.show();
            } catch (IOException e) {
                System.err.println("Error loading FXML file: " + e.getMessage());
            }
        }

    }

    

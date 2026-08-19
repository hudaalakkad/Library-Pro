package LibaryFX;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class FinalProjectLiabray2Controller implements Initializable {

    @FXML
    private TableView<Book> library_table;
    @FXML
    private TableColumn<Book, String> no_colum;
    @FXML
    private TableColumn<Book, String> title_colum;
    @FXML
    private TableColumn<Book, String> auther_colum;
    @FXML
    private TableColumn<Book, Double> price_colum;
    @FXML
    private TableColumn<Book, Integer> QLY_colum;
    @FXML
    private TableColumn<Book, String> URL_colum;
    @FXML
    private TableColumn<Book, String> date_colum;
    @FXML
    private TableColumn<Book, Double> tatal_colum;

    private final ObservableList<Book> bookList = FXCollections.observableArrayList();
    @FXML
    private Button sea_btn;
    @FXML
    private Button calc_btn;
    @FXML
    private Button brow_btn;
    @FXML
    private Button load_btn;
    @FXML
    private Button save_btn;
    @FXML
    private Button del_btn;
    @FXML
    private Button clear_btn;
    @FXML
    private Button exit_btn;
    @FXML
    private Button about_btn;
    @FXML
    private TextField search_txt;
    @FXML
    private TextField bookNo_txt;
    @FXML
    private TextField bookTitle_txt;
    @FXML
    private TextField bookAuthor_txt;
    @FXML
    private TextField borrowPrice_txt;
    @FXML
    private ComboBox<String> currency_combo;
    @FXML
    private TextField quantity_txt;
    @FXML
    private DatePicker bookDatePicker;
    @FXML
    private TextField total_txt;
    @FXML
    private TextField publisherUrl_txt;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (currency_combo != null) {
            currency_combo.setItems(FXCollections.observableArrayList("$", "₪", "JD", "€"));
        }
//"ربط أعمدة الجدول بخصائص كلاس الموديل
        no_colum.setCellValueFactory(new PropertyValueFactory<>("no"));
        title_colum.setCellValueFactory(new PropertyValueFactory<>("title"));
        auther_colum.setCellValueFactory(new PropertyValueFactory<>("author"));
        price_colum.setCellValueFactory(new PropertyValueFactory<>("price"));
        QLY_colum.setCellValueFactory(new PropertyValueFactory<>("qty"));
        URL_colum.setCellValueFactory(new PropertyValueFactory<>("url"));
        date_colum.setCellValueFactory(new PropertyValueFactory<>("date"));
        tatal_colum.setCellValueFactory(new PropertyValueFactory<>("total"));

        loadBooksFromDatabase();
    } 

    private void loadBooksFromDatabase() {
        bookList.clear();
        String query = "SELECT * FROM books";
        try (Connection conn = ProjectFX.getConnection(); PreparedStatement stmt = conn.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                bookList.add(new Book(
                        rs.getString("book_no"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getDouble("price"),
                        rs.getInt("qty"),
                        rs.getString("url"),
                        rs.getString("date"),
                        rs.getDouble("total")
                ));
            }
            library_table.setItems(bookList);
        } catch (SQLException e) {
            System.err.println("Database Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleCalculate(ActionEvent event) {
        try {
            double price = Double.parseDouble(borrowPrice_txt.getText().trim());
            int qty = Integer.parseInt(quantity_txt.getText().trim());
            double total = price * qty;
            total_txt.setText(String.valueOf(total));
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Input Error", "Please enter valid numbers!");
        }
    }

    @FXML
    private void handleSaveBook(ActionEvent event) {
        if (bookNo_txt.getText().isEmpty() || bookTitle_txt.getText().isEmpty() || total_txt.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please fill essential fields!");
            return;
        }

        String insertQuery = "INSERT INTO books (book_no, title, author, price, qty, url, date, total) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ProjectFX.getConnection(); PreparedStatement stmt = conn.prepareStatement(insertQuery)) {

            stmt.setString(1, bookNo_txt.getText().trim());
            stmt.setString(2, bookTitle_txt.getText().trim());
            stmt.setString(3, bookAuthor_txt.getText().trim());
            stmt.setDouble(4, Double.parseDouble(borrowPrice_txt.getText().trim()));
            stmt.setInt(5, Integer.parseInt(quantity_txt.getText().trim()));
            stmt.setString(6, publisherUrl_txt.getText().trim());
            stmt.setString(7, bookDatePicker.getValue() != null ? bookDatePicker.getValue().toString() : "");
            stmt.setDouble(8, Double.parseDouble(total_txt.getText().trim()));

            if (stmt.executeUpdate() > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Book saved successfully!");
                clearFields();
                loadBooksFromDatabase();
            }
        } catch (SQLException | NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to save: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeleteBook(ActionEvent event) {
        Book selected = library_table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Selection Error", "Please select a row to delete!");
            return;
        }

        String deleteQuery = "DELETE FROM books WHERE book_no = ?";
        try (Connection conn = ProjectFX.getConnection(); PreparedStatement stmt = conn.prepareStatement(deleteQuery)) {
            stmt.setString(1, selected.getNo());
            if (stmt.executeUpdate() > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Deleted", "Book deleted successfully!");
                clearFields();
                loadBooksFromDatabase();
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        String searchText = search_txt.getText().trim();
        if (searchText.isEmpty()) {
            loadBooksFromDatabase();
            return;
        }

        bookList.clear();
        String searchQuery = "SELECT * FROM books WHERE title LIKE ? OR book_no LIKE ?";
        try (Connection conn = ProjectFX.getConnection(); PreparedStatement stmt = conn.prepareStatement(searchQuery)) {

            stmt.setString(1, "%" + searchText + "%");
            stmt.setString(2, "%" + searchText + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    bookList.add(new Book(
                            rs.getString("book_no"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getDouble("price"),
                            rs.getInt("qty"),
                            rs.getString("url"),
                            rs.getString("date"),
                            rs.getDouble("total")
                    ));
                }
            }
            library_table.setItems(bookList);
        } catch (SQLException e) {
            System.err.println("Search Error: " + e.getMessage());
        }
    }

    private void handleTableClick(MouseEvent event) {
        Book selected = library_table.getSelectionModel().getSelectedItem();
        if (selected != null) {
            bookNo_txt.setText(selected.getNo());
            bookTitle_txt.setText(selected.getTitle());
            bookAuthor_txt.setText(selected.getAuthor());
            borrowPrice_txt.setText(String.valueOf(selected.getPrice()));
            quantity_txt.setText(String.valueOf(selected.getQty()));
            publisherUrl_txt.setText(selected.getUrl());
            total_txt.setText(String.valueOf(selected.getTotal()));

            if (selected.getDate() != null && !selected.getDate().isEmpty()) {
                try {
                    bookDatePicker.setValue(LocalDate.parse(selected.getDate()));
                } catch (Exception e) {
                    bookDatePicker.setValue(null);
                }
            } else {
                bookDatePicker.setValue(null);
            }
        }
    }

    @FXML
    private void handleClear(ActionEvent event) {
        clearFields();
    }

    @FXML
    private void handleExit(ActionEvent event) {
        System.exit(0);
    }

    private void clearFields() {

        bookNo_txt.clear();
        bookTitle_txt.clear();
        bookAuthor_txt.clear();
        borrowPrice_txt.clear();
        quantity_txt.clear();
        total_txt.clear();
        publisherUrl_txt.clear();
        if (bookDatePicker != null) {
            bookDatePicker.setValue(null);
        }
        if (currency_combo != null) {
            currency_combo.getSelectionModel().clearSelection();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    private void handleTableClick(SortEvent<Book> event) {
    }

    public void setPermissions(String role) {
        if (role.equals("user")) {
            save_btn.setDisable(true);
            if (del_btn != null) {
                del_btn.setDisable(true);
            }
            bookNo_txt.setEditable(false);
            bookTitle_txt.setEditable(false);
            bookAuthor_txt.setEditable(false);
            borrowPrice_txt.setEditable(false);
            quantity_txt.setEditable(false);
            total_txt.setEditable(false);
            quantity_txt.setEditable(false);

        }
    }

}

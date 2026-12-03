
package com.ferry.controller;

import com.ferry.dao.AccountDAO;
import com.ferry.model.Admin;
import com.ferry.model.Customer;
import com.ferry.util.Session;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class AuthController {

    @FXML private TextField customerUsernameField;
    @FXML private PasswordField customerPasswordField;

    @FXML private TextField adminUsernameField;
    @FXML private PasswordField adminPasswordField;

    @FXML private TextField registerNameField;
    @FXML private TextField registerPhoneField;
    @FXML private TextField registerEmailField;
    @FXML private TextField registerAddressField;
    @FXML private TextField registerUsernameField;
    @FXML private PasswordField registerPasswordField;
    @FXML private PasswordField registerConfirmPasswordField;

    private final AccountDAO accountDAO = new AccountDAO();

    @FXML
    private void handleCustomerLogin() {
        try {
            String username = customerUsernameField.getText().trim();
            String password = customerPasswordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                showAlert(Alert.AlertType.WARNING,
                        "Data belum lengkap",
                        "Masukkan username dan password.");
                return;
            }

            Customer customer = accountDAO.loginCustomer(username, password);

            if (customer == null) {
                showAlert(Alert.AlertType.ERROR,
                        "Login gagal",
                        "Username atau password customer tidak sesuai.");
                return;
            }

            Session.setCurrentAccount(customer);

            openDashboard(
                    "/com/ferry/view/user-dashboard.fxml",
                    "FerryGo | Customer"
            );

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR,
                    "Koneksi database", e.getMessage());
        }
    }

    @FXML
    private void handleAdminLogin() {
        try {
            String username = adminUsernameField.getText().trim();
            String password = adminPasswordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                showAlert(Alert.AlertType.WARNING,
                        "Data belum lengkap",
                        "Masukkan username dan password admin.");
                return;
            }

            Admin admin = accountDAO.loginAdmin(username, password);

            if (admin == null) {
                showAlert(Alert.AlertType.ERROR,
                        "Login gagal",
                        "Akun administrator tidak ditemukan atau password salah.");
                return;
            }

            Session.setCurrentAccount(admin);

            openDashboard(
                    "/com/ferry/view/admin-dashboard.fxml",
                    "FerryGo | Administrator"
            );

        } catch (Exception e) {
            e.printStackTrace();

             showAlert(
                 Alert.AlertType.ERROR,
                "Gagal membuka dashboard",
                 e.toString()
            );
        }
    }

    @FXML
    private void handleRegister() {
        try {
            String fullName = registerNameField.getText().trim();
            String phone = registerPhoneField.getText().trim();
            String email = registerEmailField.getText().trim();
            String address = registerAddressField.getText().trim();
            String username = registerUsernameField.getText().trim();
            String password = registerPasswordField.getText();
            String confirm = registerConfirmPasswordField.getText();

            if (fullName.isEmpty() || phone.isEmpty()
                    || email.isEmpty() || address.isEmpty()
                    || username.isEmpty() || password.isEmpty()
                    || confirm.isEmpty()) {

                showAlert(Alert.AlertType.WARNING,
                        "Data belum lengkap",
                        "Semua kolom pendaftaran harus diisi.");
                return;
            }

            if (password.length() < 8) {
                showAlert(Alert.AlertType.WARNING,
                        "Password terlalu pendek",
                        "Gunakan password minimal 8 karakter.");
                return;
            }

            if (!password.equals(confirm)) {
                showAlert(Alert.AlertType.WARNING,
                        "Password tidak sama",
                        "Konfirmasi password belum cocok.");
                return;
            }

            if (!email.contains("@")) {
                showAlert(Alert.AlertType.WARNING,
                        "Email tidak valid",
                        "Masukkan alamat email yang benar.");
                return;
            }

            Customer customer = new Customer(
                    0, username, "", fullName,
                    phone, email, address
            );

            accountDAO.registerCustomer(customer, password);

            showAlert(Alert.AlertType.INFORMATION,
                    "Pendaftaran berhasil",
                    "Akun berhasil dibuat. Silakan login sebagai Customer.");

            registerNameField.clear();
            registerPhoneField.clear();
            registerEmailField.clear();
            registerAddressField.clear();
            registerUsernameField.clear();
            registerPasswordField.clear();
            registerConfirmPasswordField.clear();

        } catch (java.sql.SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Pendaftaran gagal",
                    "Username atau email sudah digunakan. Periksa kembali data kamu.");

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR,
                    "Pendaftaran gagal", e.getMessage());
        }
    }

    private void openDashboard(String resource, String title)
            throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(resource)
        );

        Parent root = loader.load();

        Rectangle2D screenBounds =
                Screen.getPrimary().getVisualBounds();

        double windowWidth =
                Math.min(1060, screenBounds.getWidth() * 0.94);

        double windowHeight =
                Math.min(700, screenBounds.getHeight() * 0.90);

        Scene scene = new Scene(
                root,
                windowWidth,
                windowHeight
        );

        scene.getStylesheets().add(
                getClass().getResource(
                        "/com/ferry/css/app.css"
                ).toExternalForm()
        );

        Stage stage = (Stage)
                customerUsernameField.getScene().getWindow();

        stage.setTitle(title);

        stage.setMinWidth(Math.min(820, windowWidth));
        stage.setMinHeight(Math.min(540, windowHeight));

        // Respnsif
        stage.setMaximized(false);
        stage.setScene(scene);
        stage.setWidth(windowWidth);
        stage.setHeight(windowHeight);
        stage.centerOnScreen();
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);

        alert.setContentText(
                message == null
                        ? "Terjadi kesalahan yang tidak diketahui."
                        : message
        );

        alert.showAndWait();
    }
}

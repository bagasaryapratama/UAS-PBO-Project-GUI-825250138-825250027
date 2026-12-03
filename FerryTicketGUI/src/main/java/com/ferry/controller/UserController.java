package com.ferry.controller;

import com.ferry.dao.BookingDAO;
import com.ferry.dao.RouteDAO;
import com.ferry.dao.ScheduleDAO;
import com.ferry.model.Account;
import com.ferry.model.Booking;
import com.ferry.model.BookingSummary;
import com.ferry.model.Customer;
import com.ferry.model.FerrySchedule;
import com.ferry.model.Passenger;
import com.ferry.model.Payment;
import com.ferry.model.Route;
import com.ferry.model.Vehicle;
import com.ferry.util.Session;
import com.ferry.util.VehicleFactory;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.print.PrinterJob;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;

public class UserController {

    @FXML private Label welcomeLabel;

    @FXML private ComboBox<Route> routeCombo;
    @FXML private ComboBox<FerrySchedule> scheduleCombo;

    @FXML private CheckBox vehicleCheckBox;
    @FXML private ComboBox<String> vehicleCategoryCombo;
    @FXML private TextField plateField;

    @FXML private TextField passengerNameField;
    @FXML private TextField passengerPhoneField;
    @FXML private TextField passengerEmailField;
    @FXML private TextField passengerAddressField;

    @FXML private TableView<Passenger> passengerTable;
    @FXML private TableColumn<Passenger, String> passengerNameColumn;
    @FXML private TableColumn<Passenger, String> passengerPhoneColumn;
    @FXML private TableColumn<Passenger, String> passengerEmailColumn;

    @FXML private ComboBox<String> bankCombo;
    @FXML private TextField transferReferenceField;
    @FXML private Label bankAccountLabel;
    @FXML private Label farePreviewLabel;

    @FXML private TableView<BookingSummary> historyTable;
    @FXML private TableColumn<BookingSummary, String> historyCodeColumn;
    @FXML private TableColumn<BookingSummary, String> historyRouteColumn;
    @FXML private TableColumn<BookingSummary, String> historyDepartureColumn;
    @FXML private TableColumn<BookingSummary, Integer> historyCountColumn;
    @FXML private TableColumn<BookingSummary, String> historyTotalColumn;
    @FXML private TableColumn<BookingSummary, String> historyStatusColumn;

    private final ObservableList<Passenger> passengers =
            FXCollections.observableArrayList();

    private final ObservableList<FerrySchedule> allSchedules =
            FXCollections.observableArrayList();

    private final BookingDAO bookingDAO = new BookingDAO();
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();

    private String latestReceiptText = "";

    @FXML
    public void initialize() {

        Account account = Session.getCurrentAccount();

        if (account != null) {
            welcomeLabel.setText("Halo, " + account.getFullName());
        }

        passengerNameColumn.setCellValueFactory(
                new PropertyValueFactory<>("name"));

        passengerPhoneColumn.setCellValueFactory(
                new PropertyValueFactory<>("phone"));

        passengerEmailColumn.setCellValueFactory(
                new PropertyValueFactory<>("email"));

        passengerTable.setItems(passengers);

        historyCodeColumn.setCellValueFactory(
                new PropertyValueFactory<>("bookingCode"));

        historyRouteColumn.setCellValueFactory(
                new PropertyValueFactory<>("routeName"));

        historyDepartureColumn.setCellValueFactory(
                new PropertyValueFactory<>("departureText"));

        historyCountColumn.setCellValueFactory(
                new PropertyValueFactory<>("ticketCount"));

        historyTotalColumn.setCellValueFactory(
                new PropertyValueFactory<>("totalFormatted"));

        historyStatusColumn.setCellValueFactory(
                new PropertyValueFactory<>("paymentStatus"));

        historyTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        vehicleCategoryCombo.setItems(
                FXCollections.observableArrayList(
                        "1 - Golongan I | Sepeda kayuh / gerobak",
                        "2 - Golongan II | Motor sampai 500cc",
                        "3 - Golongan III | Motor di atas 500cc / roda tiga",
                        "4A - Golongan IV-A | Mobil penumpang < 5 meter",
                        "5A - Golongan V-A | Mobil penumpang 5–7 meter",
                        "5B - Golongan V-B | Kendaraan barang",
                        "6A - Golongan VI-A | Bus besar"
                )
        );

        bankCombo.setItems(
                FXCollections.observableArrayList(
                        "BCA", "Mandiri", "BNI", "BRI"
                )
        );

        bankCombo.setValue("BCA");

        updateBankAccount();

        vehicleCategoryCombo.setDisable(true);
        plateField.setDisable(true);

        try {
            routeCombo.setItems(
                    FXCollections.observableArrayList(
                            new RouteDAO().getAllRoutes()
                    )
            );

            allSchedules.setAll(
                    scheduleDAO.getAvailableSchedules()
            );

            updateScheduleOptions();
            loadHistory();

        } catch (Exception e) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database",
                    e.getMessage()
            );
        }

        routeCombo.setOnAction(
                event -> updateScheduleOptions()
        );

        scheduleCombo.setOnAction(
                event -> updateFarePreview()
        );

        vehicleCategoryCombo.setOnAction(
                event -> updateFarePreview()
        );

        bankCombo.setOnAction(
                event -> updateBankAccount()
        );
    }

    @FXML
    private void handleVehicleToggle() {

        boolean enabled = vehicleCheckBox.isSelected();

        vehicleCategoryCombo.setDisable(!enabled);
        plateField.setDisable(!enabled);

        if (!enabled) {
            vehicleCategoryCombo.setValue(null);
            plateField.clear();
        }

        updateFarePreview();
    }

    @FXML
    private void handleAddPassenger() {

        String name = passengerNameField.getText().trim();
        String phone = passengerPhoneField.getText().trim();
        String email = passengerEmailField.getText().trim();
        String address = passengerAddressField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()
                || email.isEmpty() || address.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Data penumpang",
                    "Lengkapi nama, nomor telepon, email, dan alamat."
            );
            return;
        }

        if (!phone.matches("[0-9+ -]{8,18}")) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Nomor telepon",
                    "Nomor telepon hanya boleh berisi angka dan simbol +, minimal 8 karakter."
            );
            return;
        }

        passengers.add(
                new Passenger(0, name, phone, address, email)
        );

        passengerNameField.clear();
        passengerPhoneField.clear();
        passengerEmailField.clear();
        passengerAddressField.clear();

        updateFarePreview();
    }

    @FXML
    private void handleRemovePassenger() {

        Passenger selected =
                passengerTable.getSelectionModel().getSelectedItem();

        if (selected != null) {
            passengers.remove(selected);
            updateFarePreview();
        }
    }

    @FXML
    private void handleCreateBooking() {

        try {

            Account account = Session.getCurrentAccount();

            if (!(account instanceof Customer)) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Sesi berakhir",
                        "Silakan login kembali sebagai Customer."
                );
                return;
            }

            FerrySchedule schedule = scheduleCombo.getValue();

            if (schedule == null) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Jadwal belum dipilih",
                        "Pilih rute dan jadwal keberangkatan terlebih dahulu."
                );
                return;
            }

            if (passengers.isEmpty()) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Penumpang belum ditambahkan",
                        "Tambahkan minimal satu penumpang ke daftar."
                );
                return;
            }

            if (schedule.getDepartureAt().isBefore(LocalDateTime.now())) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Jadwal tidak valid",
                        "Jadwal keberangkatan sudah lewat. Pilih jadwal lain."
                );
                return;
            }

            Vehicle vehicle = null;

            if (vehicleCheckBox.isSelected()) {

                if (vehicleCategoryCombo.getValue() == null
                        || plateField.getText().trim().isEmpty()) {

                    showAlert(
                            Alert.AlertType.WARNING,
                            "Data kendaraan",
                            "Pilih golongan kendaraan dan isi nomor polisi."
                    );
                    return;
                }

                String categoryCode =
                        vehicleCategoryCombo.getValue()
                                .split(" - ")[0].trim();

                String plate =
                        plateField.getText().trim().toUpperCase();

                if (!plate.matches(
                        "[A-Z]{1,2}\\s?[0-9]{1,4}\\s?[A-Z]{1,3}")) {

                    showAlert(
                            Alert.AlertType.WARNING,
                            "Nomor polisi",
                            "Format nomor polisi belum sesuai. Contoh: B 1299 AMZ."
                    );
                    return;
                }

                vehicle = VehicleFactory.create(
                        categoryCode, plate, "600"
                );
            }

            String bank = bankCombo.getValue();
            String reference = transferReferenceField.getText().trim();

            if (bank == null || reference.isEmpty()) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Data pembayaran",
                        "Pilih bank dan masukkan nomor referensi transfer."
                );
                return;
            }

            long farePerPassenger =
                    com.ferry.service.FareService.calculateFare(
                            schedule, vehicle
                    );

            long total = farePerPassenger * passengers.size();

            String accountNumber = getBankAccount(bank);

            Payment payment = new Payment(
                    0, 0, "TRANSFER BANK",
                    bank, accountNumber,
                    "PT Ferry Ticket Indonesia",
                    reference, total,
                    "MENUNGGU_KONFIRMASI",
                    LocalDateTime.now()
            );

            ArrayList<Passenger> passengerList =
                    new ArrayList<>(passengers);

            Booking booking = new Booking(
                    0, null,
                    account.getId(),
                    schedule,
                    passengerList,
                    vehicle,
                    payment,
                    total,
                    "MENUNGGU_KONFIRMASI",
                    LocalDateTime.now()
            );

            String receiptText = bookingDAO.createBooking(booking);

            latestReceiptText = receiptText;

            passengers.clear();

            vehicleCheckBox.setSelected(false);
            handleVehicleToggle();

            transferReferenceField.clear();

            loadHistory();

            showReceiptPopup(
                    receiptText,
                    "Booking berhasil dibuat"
            );

        } catch (Exception e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Booking gagal",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void handleViewReceipt() {

        BookingSummary selected =
                historyTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Pilih booking",
                    "Pilih salah satu booking pada tabel riwayat."
            );
            return;
        }

        try {

            String receiptText =
                    bookingDAO.getReceiptText(selected.getId());

            latestReceiptText = receiptText;

            showReceiptPopup(
                    receiptText,
                    "Receipt " + selected.getBookingCode()
            );

        } catch (Exception e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Receipt",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void handleShowLatestReceipt() {

        if (latestReceiptText == null
                || latestReceiptText.trim().isEmpty()) {

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Receipt terbaru",
                    "Belum ada receipt pada sesi ini. Buka tab Riwayat Booking dan pilih booking untuk melihat receipt."
            );
            return;
        }

        showReceiptPopup(
                latestReceiptText,
                "Receipt booking terakhir"
        );
    }

    /*
     * POP-UP RECEIPT
     */

    private void showReceiptPopup(
            String receiptText,
            String heading) {

        if (receiptText == null
                || receiptText.trim().isEmpty()
                || receiptText.startsWith("Receipt tidak ditemukan.")) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Receipt tidak tersedia",
                    receiptText == null
                            ? "Receipt tidak ditemukan."
                            : receiptText
            );
            return;
        }

        Stage popup = new Stage();

        Window owner = welcomeLabel.getScene() == null
                ? null
                : welcomeLabel.getScene().getWindow();

        if (owner != null) {
            popup.initOwner(owner);
        }

        popup.initModality(Modality.WINDOW_MODAL);
        popup.setResizable(true);

        Label title = new Label(
                "FERRYGO  |  RECEIPT / BOARDING PASS"
        );

        title.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 24px;" +
                "-fx-font-weight: 800;"
        );

        Label subtitle = new Label(
                heading + "  •  Dokumen perjalanan Anda"
        );

        subtitle.setWrapText(true);

        subtitle.setStyle(
                "-fx-text-fill: #DCE6FF;" +
                "-fx-font-size: 14px;"
        );

        VBox header = new VBox(7, title, subtitle);

        header.setPadding(
                new Insets(22, 26, 20, 26)
        );

        header.setStyle(
                "-fx-background-color: #14285E;"
        );

        TextArea preview = new TextArea(receiptText);

        preview.setEditable(false);
        preview.setWrapText(true);
        preview.setPrefColumnCount(90);
        preview.setPrefRowCount(42);

        preview.setStyle(
                "-fx-font-family: 'Consolas', 'Courier New';" +
                "-fx-font-size: 16px;" +
                "-fx-text-fill: #202A3A;" +
                "-fx-control-inner-background: #FFFFFF;" +
                "-fx-background-color: #FFFFFF;" +
                "-fx-border-color: #DCE2EF;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 12px;"
        );

        VBox.setVgrow(preview, Priority.ALWAYS);

        Button printButton = new Button("Cetak / Simpan PDF");

        printButton.getStyleClass().add("primary-button");

        printButton.setOnAction(
                event -> printReceipt(receiptText, popup)
        );

        Button closeButton = new Button("Tutup");

        closeButton.getStyleClass().add("secondary-button");

        closeButton.setOnAction(
                event -> popup.close()
        );

        HBox actions = new HBox(
                12,
                printButton,
                closeButton
        );

        actions.setAlignment(
                javafx.geometry.Pos.CENTER_RIGHT
        );

        actions.setPadding(
                new Insets(16, 22, 18, 22)
        );

        actions.setStyle(
                "-fx-background-color: #F4F6FA;"
        );

        BorderPane root = new BorderPane();

        root.setTop(header);
        root.setCenter(preview);
        root.setBottom(actions);

        root.setStyle(
                "-fx-background-color: #F4F6FA;"
        );

        BorderPane.setMargin(
                preview,
                new Insets(20, 22, 10, 22)
        );

        Scene scene = new Scene(root);

        java.net.URL stylesheet =
                getClass().getResource("/com/ferry/css/app.css");

        if (stylesheet != null) {
            scene.getStylesheets().add(
                    stylesheet.toExternalForm()
            );
        }

        popup.setTitle(
                "FerryGo | Receipt & Boarding Pass"
        );

        popup.setScene(scene);

        Rectangle2D screen =
                Screen.getPrimary().getVisualBounds();

        popup.setWidth(
                Math.min(1200, screen.getWidth() * 0.94)
        );

        popup.setHeight(
                Math.min(900, screen.getHeight() * 0.92)
        );

        popup.setMinWidth(
                Math.min(780, screen.getWidth() * 0.82)
        );

        popup.setMinHeight(
                Math.min(600, screen.getHeight() * 0.80)
        );

        popup.centerOnScreen();
        popup.show();
    }

    /*
     * CETAK RECEIPT
     */

    private void printReceipt(
            String receiptText,
            Stage owner) {

        PrinterJob job = PrinterJob.createPrinterJob();

        if (job == null) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Printer tidak tersedia",
                    "Tidak ada printer yang terdeteksi. Periksa koneksi printer atau pilih Microsoft Print to PDF."
            );
            return;
        }

        if (!job.showPrintDialog(owner)) {
            job.cancelJob();
            return;
        }

        try {

            job.getJobSettings().setJobName(
                    "FerryGo Receipt"
            );

            PageLayout pageLayout =
                    job.getPrinter().createPageLayout(
                            Paper.A4,
                            PageOrientation.PORTRAIT,
                            30, 30, 30, 30
                    );

            job.getJobSettings().setPageLayout(pageLayout);

            String[] lines = receiptText.split("\\R", -1);

            int linesPerPage = 44;

            int totalPages = Math.max(
                    1,
                    (int) Math.ceil(
                            lines.length / (double) linesPerPage
                    )
            );

            for (int pageIndex = 0;
                    pageIndex < totalPages;
                    pageIndex++) {

                int start = pageIndex * linesPerPage;

                int end = Math.min(
                        start + linesPerPage,
                        lines.length
                );

                String pageContent = String.join(
                        "\n",
                        Arrays.copyOfRange(lines, start, end)
                );

                Label printHeader = new Label(
                        "FERRYGO  |  RECEIPT / BOARDING PASS"
                );

                printHeader.setFont(
                        Font.font(
                                "Arial",
                                FontWeight.BOLD,
                                14
                        )
                );

                printHeader.setStyle(
                        "-fx-text-fill: #14285E;"
                );

                Label pageLabel = new Label(
                        "Halaman " + (pageIndex + 1)
                                + " dari " + totalPages
                );

                pageLabel.setFont(
                        Font.font("Arial", 9)
                );

                Text printText = new Text(pageContent);

                printText.setFont(
                        Font.font("Consolas", 10)
                );

                TextFlow textFlow = new TextFlow(printText);

                textFlow.setPrefWidth(
                        pageLayout.getPrintableWidth() - 24
                );

                textFlow.setMaxWidth(
                        pageLayout.getPrintableWidth() - 24
                );

                textFlow.setLineSpacing(1);

                VBox printPage = new VBox(
                        8,
                        printHeader,
                        pageLabel,
                        new Separator(),
                        textFlow
                );

                printPage.setPadding(
                        new Insets(8)
                );

                printPage.setPrefSize(
                        pageLayout.getPrintableWidth(),
                        pageLayout.getPrintableHeight()
                );

                printPage.setStyle(
                        "-fx-background-color: white;"
                );

                printPage.resize(
                        pageLayout.getPrintableWidth(),
                        pageLayout.getPrintableHeight()
                );

                printPage.applyCss();
                printPage.layout();

                if (!job.printPage(pageLayout, printPage)) {

                    job.cancelJob();

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Gagal mencetak",
                            "Printer tidak dapat menerima halaman "
                                    + (pageIndex + 1) + "."
                    );

                    return;
                }
            }

            if (job.endJob()) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Cetak receipt",
                        "Receipt berhasil dikirim ke printer. Pilih Microsoft Print to PDF jika ingin menyimpannya sebagai PDF."
                );

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Cetak receipt",
                        "Dokumen gagal dikirim ke printer."
                );
            }

        } catch (Exception e) {

            job.cancelJob();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Cetak receipt",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void handleRefreshHistory() {

        loadHistory();

        try {

            allSchedules.setAll(
                    scheduleDAO.getAvailableSchedules()
            );

            updateScheduleOptions();

        } catch (Exception e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Jadwal",
                    e.getMessage()
            );
        }
    }

    @FXML
    private void handleLogout() throws Exception {

        Session.clear();

        Parent root = FXMLLoader.load(
                getClass().getResource(
                        "/com/ferry/view/login.fxml"
                )
        );

        Scene scene = new Scene(root, 1120, 760);

        scene.getStylesheets().add(
                getClass().getResource(
                        "/com/ferry/css/app.css"
                ).toExternalForm()
        );

        Stage stage = (Stage) welcomeLabel
                .getScene().getWindow();

        stage.setTitle("FerryGo | Login");
        stage.setScene(scene);
    }

    private void updateScheduleOptions() {

        Route selectedRoute = routeCombo.getValue();

        ObservableList<FerrySchedule> filtered =
                FXCollections.observableArrayList();

        for (FerrySchedule schedule : allSchedules) {

            if (selectedRoute == null
                    || schedule.getRoute().getId()
                    == selectedRoute.getId()) {

                filtered.add(schedule);
            }
        }

        scheduleCombo.setItems(filtered);

        if (!filtered.isEmpty()) {
            scheduleCombo.setValue(filtered.get(0));
        }

        updateFarePreview();
    }

    private void updateFarePreview() {

        FerrySchedule schedule =
                scheduleCombo == null
                        ? null
                        : scheduleCombo.getValue();

        if (schedule == null) {

            farePreviewLabel.setText(
                    "Pilih jadwal untuk melihat estimasi tarif."
            );

            return;
        }

        Vehicle vehicle = null;

        if (vehicleCheckBox.isSelected()
                && vehicleCategoryCombo.getValue() != null) {

            String code = vehicleCategoryCombo.getValue()
                    .split(" - ")[0].trim();

            vehicle = VehicleFactory.create(
                    code, "PREVIEW", "600"
            );
        }

        long fare =
                com.ferry.service.FareService.calculateFare(
                        schedule, vehicle
                );

        farePreviewLabel.setText(
                "Estimasi per tiket: " + formatRupiah(fare)
                        + "  |  Jumlah tiket: " + passengers.size()
                        + "  |  Total sementara: "
                        + formatRupiah(fare * passengers.size())
        );
    }

    private void updateBankAccount() {

        String bank = bankCombo.getValue();

        if (bank != null) {

            bankAccountLabel.setText(
                    "Transfer ke " + bank
                            + "  |  " + getBankAccount(bank)
                            + "  |  a.n. PT Ferry Ticket Indonesia"
            );
        }
    }

    private String getBankAccount(String bank) {

        if (bank.equals("Mandiri")) {
            return "1300012345678";
        }

        if (bank.equals("BNI")) {
            return "0123456789";
        }

        if (bank.equals("BRI")) {
            return "020101234567890";
        }

        return "1234567890";
    }

    private void loadHistory() {

        try {

            Account account = Session.getCurrentAccount();

            if (account != null) {

                historyTable.setItems(
                        FXCollections.observableArrayList(
                                bookingDAO.getCustomerBookings(
                                        account.getId()
                                )
                        )
                );
            }

        } catch (Exception e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Riwayat booking",
                    e.getMessage()
            );
        }
    }

    private String formatRupiah(long amount) {

        return String.format(
                "Rp%,d",
                amount
        ).replace(',', '.');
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
                        ? "Terjadi kesalahan."
                        : message
        );

        alert.showAndWait();
    }
}

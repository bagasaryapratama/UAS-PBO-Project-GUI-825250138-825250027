package com.ferry.controller;

import com.ferry.dao.BookingDAO;
import com.ferry.dao.PaymentDAO;
import com.ferry.dao.RouteDAO;
import com.ferry.dao.ScheduleDAO;
import com.ferry.model.Account;
import com.ferry.model.Admin;
import com.ferry.model.BookingSummary;
import com.ferry.model.FerrySchedule;
import com.ferry.model.Route;
import com.ferry.model.ServiceType;
import com.ferry.util.Session;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

public class AdminController {
    @FXML private Label adminWelcomeLabel;
    @FXML private ComboBox<Route> routeCombo;
    @FXML private TextField ferryNameField;
    @FXML private ComboBox<ServiceType> serviceCombo;
    @FXML private DatePicker departureDatePicker;
    @FXML private ComboBox<String> departureTimeCombo;
    @FXML private TextField deckField;
    @FXML private CheckBox activeCheckBox;
    @FXML private TableView<FerrySchedule> scheduleTable;
    @FXML private TableColumn<FerrySchedule, Integer> scheduleIdColumn;
    @FXML private TableColumn<FerrySchedule, Route> scheduleRouteColumn;
    @FXML private TableColumn<FerrySchedule, String> scheduleFerryColumn;
    @FXML private TableColumn<FerrySchedule, ServiceType> scheduleServiceColumn;
    @FXML private TableColumn<FerrySchedule, String> scheduleDepartureColumn;
    @FXML private TableColumn<FerrySchedule, Integer> scheduleDeckColumn;
    @FXML private TableView<BookingSummary> bookingsTable;
    @FXML private TableColumn<BookingSummary, String> bookingCodeColumn;
    @FXML private TableColumn<BookingSummary, String> bookingCustomerColumn;
    @FXML private TableColumn<BookingSummary, String> bookingRouteColumn;
    @FXML private TableColumn<BookingSummary, String> bookingDepartureColumn;
    @FXML private TableColumn<BookingSummary, Integer> bookingCountColumn;
    @FXML private TableColumn<BookingSummary, String> bookingTotalColumn;
    @FXML private TableColumn<BookingSummary, String> bookingPaymentColumn;
    @FXML private TableColumn<BookingSummary, String> bookingBankColumn;
    @FXML private TableColumn<BookingSummary, String> bookingReferenceColumn;

    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private FerrySchedule selectedSchedule;

    @FXML
    public void initialize() {
        Account account = Session.getCurrentAccount();
        if (account != null) adminWelcomeLabel.setText("Administrator: " + account.getFullName());

        scheduleIdColumn.setCellValueFactory(new PropertyValueFactory<FerrySchedule, Integer>("id"));
        scheduleRouteColumn.setCellValueFactory(new PropertyValueFactory<FerrySchedule, Route>("route"));
        scheduleFerryColumn.setCellValueFactory(new PropertyValueFactory<FerrySchedule, String>("ferryName"));
        scheduleServiceColumn.setCellValueFactory(new PropertyValueFactory<FerrySchedule, ServiceType>("serviceType"));
        scheduleDepartureColumn.setCellValueFactory(new PropertyValueFactory<FerrySchedule, String>("departureText"));
        scheduleDeckColumn.setCellValueFactory(new PropertyValueFactory<FerrySchedule, Integer>("deck"));
        scheduleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        bookingCodeColumn.setCellValueFactory(new PropertyValueFactory<BookingSummary, String>("bookingCode"));
        bookingCustomerColumn.setCellValueFactory(new PropertyValueFactory<BookingSummary, String>("customerName"));
        bookingRouteColumn.setCellValueFactory(new PropertyValueFactory<BookingSummary, String>("routeName"));
        bookingDepartureColumn.setCellValueFactory(new PropertyValueFactory<BookingSummary, String>("departureText"));
        bookingCountColumn.setCellValueFactory(new PropertyValueFactory<BookingSummary, Integer>("ticketCount"));
        bookingTotalColumn.setCellValueFactory(new PropertyValueFactory<BookingSummary, String>("totalFormatted"));
        bookingPaymentColumn.setCellValueFactory(new PropertyValueFactory<BookingSummary, String>("paymentStatus"));
        bookingBankColumn.setCellValueFactory(new PropertyValueFactory<BookingSummary, String>("bankName"));
        bookingReferenceColumn.setCellValueFactory(new PropertyValueFactory<BookingSummary, String>("transferReference"));
        bookingsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        serviceCombo.setItems(FXCollections.observableArrayList(ServiceType.values()));
        ArrayList<String> departureTimes = new ArrayList<String>();
        for (int hour = 0; hour < 24; hour++) {
            departureTimes.add(String.format("%02d:00", hour));
            departureTimes.add(String.format("%02d:30", hour));
        }
        departureTimeCombo.setItems(FXCollections.observableArrayList(departureTimes));
        activeCheckBox.setSelected(true);
        departureDatePicker.setValue(java.time.LocalDate.now().plusDays(1));

        scheduleTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) fillScheduleForm(newValue);
        });
        loadInitialData();
    }

    @FXML
    private void handleAddSchedule() {
        try {
            FerrySchedule schedule = readScheduleForm(0);
            scheduleDAO.insert(schedule);
            clearScheduleForm();
            loadSchedules();
            showAlert(Alert.AlertType.INFORMATION, "Jadwal ditambahkan", "Jadwal ferry berhasil ditambahkan.");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal menambahkan jadwal", e.getMessage());
        }
    }

    @FXML
    private void handleUpdateSchedule() {
        if (selectedSchedule == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih jadwal", "Pilih jadwal pada tabel sebelum mengubah data.");
            return;
        }
        try {
            FerrySchedule schedule = readScheduleForm(selectedSchedule.getId());
            scheduleDAO.update(schedule);
            clearScheduleForm();
            loadSchedules();
            showAlert(Alert.AlertType.INFORMATION, "Jadwal diperbarui", "Perubahan jadwal berhasil disimpan.");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Gagal mengubah jadwal", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteSchedule() {
        if (selectedSchedule == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih jadwal", "Pilih jadwal yang ingin dihapus.");
            return;
        }
        try {
            scheduleDAO.delete(selectedSchedule.getId());
            clearScheduleForm();
            loadSchedules();
            showAlert(Alert.AlertType.INFORMATION, "Jadwal dihapus", "Jadwal berhasil dihapus.");
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Tidak dapat menghapus", "Jadwal mungkin sudah digunakan dalam booking. " + e.getMessage());
        }
    }

    @FXML
    private void handleClearScheduleForm() {
        clearScheduleForm();
    }

    @FXML
    private void handleRefreshBookings() {
        loadBookings();
    }

    @FXML
    private void handleConfirmPayment() {
        BookingSummary selected = bookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Pilih booking", "Pilih booking yang akan dikonfirmasi.");
            return;
        }
        if (!"MENUNGGU_KONFIRMASI".equals(selected.getPaymentStatus())) {
            showAlert(Alert.AlertType.INFORMATION, "Tidak perlu konfirmasi", "Status pembayaran booking ini bukan menunggu konfirmasi.");
            return;
        }
        try {
            Account account = Session.getCurrentAccount();
            if (!(account instanceof Admin)) return;
            boolean updated = paymentDAO.confirmPayment(selected.getId(), account.getId());
            if (updated) showAlert(Alert.AlertType.INFORMATION, "Pembayaran dikonfirmasi", "Booking " + selected.getBookingCode() + " telah ditandai PAID.");
            else showAlert(Alert.AlertType.WARNING, "Tidak berubah", "Pembayaran tidak ditemukan atau sudah dikonfirmasi.");
            loadBookings();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Konfirmasi gagal", e.getMessage());
        }
    }

    @FXML
    private void handleLogout() throws Exception {
        Session.clear();
        Parent root = FXMLLoader.load(getClass().getResource("/com/ferry/view/login.fxml"));
        Scene scene = new Scene(root, 1120, 760);
        scene.getStylesheets().add(getClass().getResource("/com/ferry/css/app.css").toExternalForm());
        Stage stage = (Stage) adminWelcomeLabel.getScene().getWindow();
        stage.setTitle("FerryGo | Login");
        stage.setScene(scene);
    }

    private void loadInitialData() {
        try {
            routeCombo.setItems(FXCollections.observableArrayList(new RouteDAO().getAllRoutes()));
            if (!routeCombo.getItems().isEmpty()) routeCombo.setValue(routeCombo.getItems().get(0));
            loadSchedules();
            loadBookings();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Database", e.getMessage());
        }
    }

    private void loadSchedules() {
        try {
            ArrayList<FerrySchedule> schedules = scheduleDAO.getAllSchedules();
            scheduleTable.setItems(FXCollections.observableArrayList(schedules));
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Jadwal", e.getMessage());
        }
    }

    private void loadBookings() {
        try {
            bookingsTable.setItems(FXCollections.observableArrayList(bookingDAO.getAllBookings()));
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Daftar booking", e.getMessage());
        }
    }

    private FerrySchedule readScheduleForm(int id) {
        Route route = routeCombo.getValue();
        String ferry = ferryNameField.getText().trim();
        ServiceType service = serviceCombo.getValue();
        if (route == null || ferry.isEmpty() || service == null || departureDatePicker.getValue() == null
                || departureTimeCombo.getValue() == null || deckField.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Lengkapi rute, nama kapal, layanan, tanggal, waktu, dan deck.");
        }
        int deck = Integer.parseInt(deckField.getText().trim());
        if (deck < 1) throw new IllegalArgumentException("Deck minimal 1.");
        LocalTime time = LocalTime.parse(departureTimeCombo.getValue());
        LocalDateTime departure = LocalDateTime.of(departureDatePicker.getValue(), time);
        if (!departure.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Waktu keberangkatan harus berada di masa depan.");
        }
        LocalDateTime checkIn = departure.minusMinutes(60);
        return new FerrySchedule(id, route, ferry, service, departure, checkIn,
                service.getDurationMinutes(), deck, activeCheckBox.isSelected());
    }

    private void fillScheduleForm(FerrySchedule schedule) {
        selectedSchedule = schedule;
        routeCombo.setValue(schedule.getRoute());
        ferryNameField.setText(schedule.getFerryName());
        serviceCombo.setValue(schedule.getServiceType());
        departureDatePicker.setValue(schedule.getDepartureAt().toLocalDate());
        departureTimeCombo.setValue(schedule.getDepartureAt().toLocalTime().toString().substring(0, 5));
        deckField.setText(String.valueOf(schedule.getDeck()));
        activeCheckBox.setSelected(schedule.isActive());
    }

    private void clearScheduleForm() {
        selectedSchedule = null;
        scheduleTable.getSelectionModel().clearSelection();
        ferryNameField.clear();
        serviceCombo.setValue(null);
        departureDatePicker.setValue(java.time.LocalDate.now().plusDays(1));
        departureTimeCombo.setValue(null);
        deckField.clear();
        activeCheckBox.setSelected(true);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message == null ? "Terjadi kesalahan." : message);
        alert.showAndWait();
    }
}

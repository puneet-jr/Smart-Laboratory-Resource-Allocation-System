package com.smartlab.desktop;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.collections.FXCollections;

public class TechnicianConsoleController {
    @FXML
    private Label statusLabel;
    @FXML private TextField apiUrlField;
    @FXML private TextField tokenField;
    @FXML private TextField bookingIdField;
    @FXML private TextField resourceIdField;
    @FXML private TextField maintenanceDescriptionField;
    @FXML private TableView<TechnicianApiClient.OccupancyRow> occupancyTable;
    @FXML private TableColumn<TechnicianApiClient.OccupancyRow, String> resourceColumn;
    @FXML private TableColumn<TechnicianApiClient.OccupancyRow, String> statusColumn;
    @FXML private TableColumn<TechnicianApiClient.OccupancyRow, String> bookingColumn;
    @FXML private TableColumn<TechnicianApiClient.OccupancyRow, String> nextBookingColumn;
    private final TechnicianApiClient api = new TechnicianApiClient();

    @FXML
    private void initialize() {
        resourceColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().resourceName()));
        statusColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().resourceStatus()));
        bookingColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().bookingStatus()));
        nextBookingColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().nextBookingStart()));
    }

    @FXML
    private void refreshOccupancy() {
        try {
            occupancyTable.setItems(FXCollections.observableArrayList(api.occupancy(apiUrlField.getText(), tokenField.getText())));
            statusLabel.setText("Occupancy refreshed.");
        } catch (Exception exception) { statusLabel.setText("Refresh failed: " + exception.getMessage()); }
    }

    @FXML private void checkIn() { updateBooking(true); }
    @FXML private void checkOut() { updateBooking(false); }
    private void updateBooking(boolean checkIn) {
        try {
            if (checkIn) api.checkIn(apiUrlField.getText(), tokenField.getText(), bookingIdField.getText());
            else api.checkOut(apiUrlField.getText(), tokenField.getText(), bookingIdField.getText());
            statusLabel.setText(checkIn ? "Check-in recorded." : "Check-out recorded.");
            refreshOccupancy();
        } catch (Exception exception) { statusLabel.setText("Update failed: " + exception.getMessage()); }
    }
    @FXML private void beginMaintenance() {
        try {
            api.beginMaintenance(apiUrlField.getText(), tokenField.getText(), resourceIdField.getText(), maintenanceDescriptionField.getText());
            statusLabel.setText("Maintenance recorded."); refreshOccupancy();
        } catch (Exception exception) { statusLabel.setText("Maintenance update failed: " + exception.getMessage()); }
    }
    @FXML private void returnToService() {
        try {
            api.returnToService(apiUrlField.getText(), tokenField.getText(), resourceIdField.getText());
            statusLabel.setText("Resource returned to service."); refreshOccupancy();
        } catch (Exception exception) { statusLabel.setText("Return-to-service failed: " + exception.getMessage()); }
    }
}

package com.insurance.controller;

import com.insurance.dao.DerivativeDao;
import com.insurance.dao.InsuranceDaoImpl;
import com.insurance.exception.InsuranceNotFoundException;
import com.insurance.exception.ValidationException;
import com.insurance.model.*;
import com.insurance.service.DerivativeService;
import com.insurance.service.InsuranceService;
import com.insurance.util.DatabaseConnectionManager;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import java.time.LocalDate;

import java.util.UUID;

import javafx.scene.layout.GridPane;
import com.insurance.dao.ClientDao;

public class MainController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(MainController.class);

    private InsuranceService insuranceService;
    private DerivativeService derivativeService;

    @FXML
    private ComboBox<String> insuranceTypeCombo;
    @FXML
    private ComboBox<Client> clientCombo;
    private ClientDao clientDao;
    private ObservableList<Client> clientsData = FXCollections.observableArrayList();
    private javafx.collections.transformation.FilteredList<Client> filteredClients;
    @FXML
    private TextField baseCostField;
    @FXML
    private TextField baseRiskField;
    @FXML
    private TextField coverageAmountField;
    @FXML
    private TextField deductibleField;
    @FXML
    private DatePicker startDatePicker;
    @FXML
    private DatePicker endDatePicker;
    @FXML
    private ComboBox<InsuranceStatus> statusCombo;
    @FXML
    private VBox typeSpecificFieldsBox;
    @FXML
    private TableView<Insurance> insuranceTable;
    @FXML
    private TableColumn<Insurance, String> typeCol;
    @FXML
    private TableColumn<Insurance, String> clientCol;
    @FXML
    private TableColumn<Insurance, Number> baseCostCol;
    @FXML
    private TableColumn<Insurance, Number> finalCostCol;
    @FXML
    private TableColumn<Insurance, Number> riskCol;
    @FXML
    private TableColumn<Insurance, Number> coverageCol;
    @FXML
    private TableColumn<Insurance, Number> deductibleCol;
    @FXML
    private TableColumn<Insurance, String> statusCol;
    @FXML
    private TableColumn<Insurance, String> startDateCol;
    @FXML
    private TableColumn<Insurance, String> endDateCol;
    @FXML
    private Label statusLabel;
    @FXML
    private Label bottomStatusLabel;

    @FXML
    private ComboBox<Client> filterClientCombo;
    @FXML
    private ComboBox<String> filterTypeCombo;
    @FXML
    private ComboBox<InsuranceStatus> filterStatusCombo;
    @FXML
    private TextField filterMinCost;
    @FXML
    private TextField filterMaxCost;

    private javafx.collections.transformation.FilteredList<Insurance> filteredInsurances;

    @FXML
    private TextField clientNameInput;
    @FXML
    private TextField clientPhoneInput;
    @FXML
    private TextField clientEmailInput;
    @FXML
    private TableView<Client> clientsTable;
    @FXML
    private TableColumn<Client, String> cNameCol;
    @FXML
    private TableColumn<Client, String> cPhoneCol;
    @FXML
    private TableColumn<Client, String> cEmailCol;

    private Client selectedClientForEdit = null;

    @FXML
    private TextField derivativeNameField;
    @FXML
    private ListView<Derivative> derivativesList;
    @FXML
    private TableView<Insurance> obligationsTable;
    @FXML
    private TableColumn<Insurance, String> obTypeCol;
    @FXML
    private TableColumn<Insurance, String> obClientCol;
    @FXML
    private TableColumn<Insurance, Number> obFinalCostCol;
    @FXML
    private TableColumn<Insurance, Number> obRiskCol;
    @FXML
    private TableColumn<Insurance, Number> obCoverageCol;
    @FXML
    private TableColumn<Insurance, Number> obDeductibleCol;
    @FXML
    private TableColumn<Insurance, String> obStatusCol;
    @FXML
    private TableColumn<Insurance, String> obStartDateCol;
    @FXML
    private TableColumn<Insurance, String> obEndDateCol;
    @FXML
    private Label totalValueLabel;
    @FXML
    private Label obligationsCountLabel;
    @FXML
    private TextField minCostField;
    @FXML
    private TextField maxCostField;

    private ObservableList<Insurance> insuranceData = FXCollections.observableArrayList();
    private ObservableList<Derivative> derivativesData = FXCollections.observableArrayList();
    private ObservableList<Insurance> obligationsData = FXCollections.observableArrayList();

    private Insurance selectedInsurance = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("MainController initializing...");

        DatabaseConnectionManager dbManager = DatabaseConnectionManager.getInstance();
        InsuranceDaoImpl insuranceDao = new InsuranceDaoImpl(dbManager);
        DerivativeDao derivativeDao = new DerivativeDao(dbManager, insuranceDao);
        clientDao = new ClientDao(dbManager);
        insuranceService = new InsuranceService(insuranceDao);
        derivativeService = new DerivativeService(derivativeDao, insuranceDao);

        setupInsuranceTypeCombo();
        setupClientCombo();
        loadClients();
        statusCombo.setItems(javafx.collections.FXCollections.observableArrayList(InsuranceStatus.values()));
        setupInsuranceTable();
        setupDerivativesUI();
        loadInsurances();
        loadDerivatives();

        setupClientTable();

        filterClientCombo.setItems(clientsData);
        filterClientCombo.setConverter(clientCombo.getConverter());

        filterTypeCombo.setItems(FXCollections.observableArrayList("Auto", "Health", "Property", "Travel", "Life"));
        filterStatusCombo.setItems(FXCollections.observableArrayList(InsuranceStatus.values()));

        logger.info("MainController initialized successfully");
    }

    private void setupInsuranceTypeCombo() {
        insuranceTypeCombo.setItems(FXCollections.observableArrayList(
                "Auto", "Health", "Property", "Travel", "Life"
        ));
        insuranceTypeCombo.setOnAction(e -> rebuildTypeSpecificFields());
    }

    private void setupInsuranceTable() {
        typeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getType()));
        clientCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getClientName()));
        baseCostCol.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getBaseCost()));
        finalCostCol.setCellValueFactory(cell -> new SimpleDoubleProperty(
                Math.round(cell.getValue().calculateFinalCost() * 100.0) / 100.0));
        riskCol.setCellValueFactory(cell -> new SimpleDoubleProperty(
                Math.round(cell.getValue().calculateRealRisk() * 1000.0) / 1000.0));
        filteredInsurances = new javafx.collections.transformation.FilteredList<>(insuranceData, p -> true);
        insuranceTable.setItems(filteredInsurances);
        coverageCol.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getCoverageAmount()));
        deductibleCol.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getDeductible()));
        statusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus().name()));
        startDateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStartDate().toString()));
        endDateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEndDate().toString()));

        insuranceTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> populateFormFromInsurance(newVal));
    }


    private void setupClientTable() {
        cNameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        cPhoneCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPhone()));
        cEmailCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));

        clientsTable.setItems(clientsData);

        clientsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedClientForEdit = newVal;
                clientNameInput.setText(newVal.getName());
                clientPhoneInput.setText(newVal.getPhone());
                clientEmailInput.setText(newVal.getEmail());
            }
        });
    }

    private void setupDerivativesUI() {
        derivativesList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Derivative d, boolean empty) {
                super.updateItem(d, empty);
                setText(empty || d == null ? null :
                        String.format("%s  [%.2f$]", d.getName(), d.calculateTotalValue()));
            }
        });
        derivativesList.setItems(derivativesData);

        derivativesList.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> loadObligationsForDerivative(newVal));

        obTypeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getType()));
        obClientCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getClientName()));
        obFinalCostCol.setCellValueFactory(cell -> new SimpleDoubleProperty(
                Math.round(cell.getValue().calculateFinalCost() * 100.0) / 100.0));
        obRiskCol.setCellValueFactory(cell -> new SimpleDoubleProperty(
                Math.round(cell.getValue().calculateRealRisk() * 1000.0) / 1000.0));
        obligationsTable.setItems(obligationsData);
        obCoverageCol.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getCoverageAmount()));
        obDeductibleCol.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getDeductible()));
        obStatusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStatus().name()));
        obStartDateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getStartDate().toString()));
        obEndDateCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEndDate().toString()));


    }

    private void setupClientCombo() {
        filteredClients = new javafx.collections.transformation.FilteredList<>(clientsData, p -> true);
        clientCombo.setItems(filteredClients);

        clientCombo.setConverter(new javafx.util.StringConverter<Client>() {
            @Override
            public String toString(Client client) {
                return client == null ? "" : client.getName() + " (" + client.getPhone() + ")";
            }

            @Override
            public Client fromString(String string) {
                if (string == null || string.trim().isEmpty()) return null;

                return clientsData.stream()
                        .filter(c -> toString(c).equals(string))
                        .findFirst()
                        .orElse(null);
            }
        });

        clientCombo.setEditable(true);

        clientCombo.getEditor().textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                filteredClients.setPredicate(p -> true);
                return;
            }

            boolean isFullToString = clientsData.stream()
                    .anyMatch(client -> clientCombo.getConverter().toString(client).equals(newValue));

            if (isFullToString) {
                return;
            }

            filteredClients.setPredicate(client -> {
                String search = newValue.toLowerCase();
                return client.getName().toLowerCase().contains(search) ||
                        (client.getPhone() != null && client.getPhone().contains(search));
            });

            clientCombo.show();
        });

        clientCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                javafx.application.Platform.runLater(() -> {
                    String correctText = clientCombo.getConverter().toString(newVal);
                    if (!clientCombo.getEditor().getText().equals(correctText)) {
                        clientCombo.getEditor().setText(correctText);
                    }
                });
            }
        });
    }

    private void loadClients() {
        clientsData.setAll(clientDao.findAll());
    }

    @FXML
    private void handleAddClient() {
        Dialog<Client> dialog = new Dialog<>();
        dialog.setTitle("New Client");
        dialog.setHeaderText("Add a new client to the database");

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        TextField nameField = new TextField();
        nameField.setId("dialogNameField");

        TextField phoneField = new TextField();
        phoneField.setId("dialogPhoneField");

        TextField emailField = new TextField();
        emailField.setId("dialogEmailField");

        grid.add(label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(label("Phone:"), 0, 1);
        grid.add(phoneField, 1, 1);
        grid.add(label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setStyle("-fx-background-color: #1a1a2e;");

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn && !nameField.getText().trim().isEmpty()) {
                return new Client(UUID.randomUUID().toString(),
                        nameField.getText(), phoneField.getText(), emailField.getText());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(client -> {
            clientDao.save(client);
            loadClients();
            clientCombo.setValue(client);
        });
    }

    @FXML
    private void handleAddInsurance() {
        try {
            Insurance insurance = buildInsuranceFromForm();
            insuranceService.createInsurance(insurance);
            loadInsurances();
            handleClearInsuranceForm();
            setStatus("✅ Insurance added: " + insurance.getClientName());
        } catch (ValidationException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", e.getMessage());
            logger.error("Validation error on add: {}", e.getMessage());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to add insurance: " + e.getMessage());
            logger.error("Error adding insurance", e);
        }
    }

    @FXML
    private void handleUpdateInsurance() {
        if (selectedInsurance == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an insurance to update.");
            return;
        }
        try {
            Insurance updated = buildInsuranceFromForm();
            updated.setId(selectedInsurance.getId());
            insuranceService.updateInsurance(updated);
            loadInsurances();
            handleClearInsuranceForm();
            setStatus("✏️ Insurance updated: " + updated.getClientName());
        } catch (ValidationException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", e.getMessage());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to update: " + e.getMessage());
            logger.error("Error updating insurance", e);
        }
    }

    @FXML
    private void handleFilterInsurances() {
        Client selectedClient = filterClientCombo.getValue();
        String selectedType = filterTypeCombo.getValue();
        InsuranceStatus selectedStatus = filterStatusCombo.getValue();

        double min = filterMinCost.getText().isEmpty() ? 0 : parseDouble(filterMinCost.getText(), "Min Cost");
        double max = filterMaxCost.getText().isEmpty() ? Double.MAX_VALUE : parseDouble(filterMaxCost.getText(), "Max Cost");

        filteredInsurances.setPredicate(ins -> {
            if (selectedClient != null && !ins.getClientId().equals(selectedClient.getId())) return false;
            if (selectedType != null && !ins.getType().equals(selectedType)) return false;
            if (selectedStatus != null && ins.getStatus() != selectedStatus) return false;
            double cost = ins.calculateFinalCost();
            if (cost < min || cost > max) return false;

            return true;
        });
        setStatus("🔍 Table filtered.");
    }

    @FXML
    private void handleClearFilters() {
        filterClientCombo.setValue(null);
        filterTypeCombo.setValue(null);
        filterStatusCombo.setValue(null);
        filterMinCost.clear();
        filterMaxCost.clear();
        filteredInsurances.setPredicate(p -> true);
        setStatus("✅ Filters cleared.");
    }

    @FXML
    private void handleDeleteInsurance() {
        Insurance selected = insuranceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an insurance to delete.");
            return;
        }
        try {
            insuranceService.deleteInsurance(selected.getId());
            loadInsurances();
            loadDerivatives();
            Derivative selectedDeriv = derivativesList.getSelectionModel().getSelectedItem();
            if (selectedDeriv != null) {
                Derivative refreshedDeriv = derivativeService.getDerivativeById(selectedDeriv.getId());
                loadObligationsForDerivative(refreshedDeriv);
            }
            handleClearInsuranceForm();
            setStatus("🗑️ Insurance deleted: " + selected.getClientName());
        } catch (InsuranceNotFoundException e) {
            showAlert(Alert.AlertType.ERROR, "Not Found", e.getMessage());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete: " + e.getMessage());
            logger.error("Error deleting insurance", e);
        }
    }

    @FXML
    private void handleRefreshInsurances() {
        // Uncomment for email log of critical error
        // logger.error("TEST CRITICAL ERROR: Перевірка пошти!", new RuntimeException("Тестовий виняток"));
        loadInsurances();
        setStatus("🔃 Insurance list refreshed");
    }

    @FXML
    private void handleClearInsuranceForm() {
        insuranceTypeCombo.setValue(null);
        clientCombo.setValue(null);
        baseCostField.clear();
        baseRiskField.clear();
        coverageAmountField.clear();
        deductibleField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        statusCombo.setValue(null);
        typeSpecificFieldsBox.getChildren().clear();
        selectedInsurance = null;
        insuranceTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSaveClientTab() {
        String name = clientNameInput.getText().trim();
        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Client Name cannot be empty.");
            return;
        }
        Client newClient = new Client(java.util.UUID.randomUUID().toString(), name,
                clientPhoneInput.getText().trim(),
                clientEmailInput.getText().trim());
        clientDao.save(newClient);
        loadClients();
        handleClearClientTab();
        setStatus("✅ Client added: " + name);
    }

    @FXML
    private void handleUpdateClientTab() {
        if (selectedClientForEdit == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a client to update.");
            return;
        }
        String name = clientNameInput.getText().trim();
        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Client Name cannot be empty.");
            return;
        }

        Client updatedClient = new Client(selectedClientForEdit.getId(), name,
                clientPhoneInput.getText().trim(),
                clientEmailInput.getText().trim());
        clientDao.update(updatedClient);

        loadClients();
        loadInsurances();
        handleClearClientTab();
        setStatus("✏️ Client updated: " + name);
    }

    @FXML
    private void handleDeleteClientTab() {
        if (selectedClientForEdit == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a client to delete.");
            return;
        }

        boolean hasLinkedInsurances = insuranceData.stream()
                .anyMatch(ins -> ins.getClientId().equals(selectedClientForEdit.getId()));

        if (hasLinkedInsurances) {
            showAlert(Alert.AlertType.ERROR, "Cannot Delete",
                    "Неможливо видалити клієнта: у нього є збережені страхування! Спочатку видаліть усі його поліси.");
            return;
        }
        String deletedName = selectedClientForEdit.getName();

        clientDao.delete(selectedClientForEdit.getId());

        loadClients();
        handleClearClientTab();

        setStatus("🗑️ Client deleted: " + deletedName);
    }

    @FXML
    private void handleClearClientTab() {
        clientNameInput.clear();
        clientPhoneInput.clear();
        clientEmailInput.clear();
        selectedClientForEdit = null;
        clientsTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleCreateDerivative() {
        String name = derivativeNameField.getText().trim();
        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation", "Please enter a derivative name.");
            return;
        }
        try {
            derivativeService.createDerivative(name);
            loadDerivatives();
            derivativeNameField.clear();
            setStatus("✅ Derivative created: " + name);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to create derivative: " + e.getMessage());
            logger.error("Error creating derivative", e);
        }
    }

    @FXML
    private void handleDeleteDerivative() {
        Derivative selected = derivativesList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a derivative to delete.");
            return;
        }
        try {
            derivativeService.deleteDerivative(selected.getId());
            loadDerivatives();
            obligationsData.clear();
            updateDerivativeStats(null);
            setStatus("🗑️ Derivative deleted: " + selected.getName());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete: " + e.getMessage());
        }
    }

    @FXML
    private void handleAddObligation() {
        Derivative selectedDerivative = derivativesList.getSelectionModel().getSelectedItem();
        if (selectedDerivative == null) {
            showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select a derivative first.");
            return;
        }

        Dialog<Insurance> dialog = new Dialog<>();
        dialog.setTitle("Select Insurance");
        dialog.setHeaderText("Select an insurance to add to: " + selectedDerivative.getName());
        dialog.getDialogPane().setStyle("-fx-background-color: #1a1a2e; -fx-text-fill: white;");

        ButtonType addBtnType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addBtnType, ButtonType.CANCEL);

        VBox vbox = new VBox(10);
        vbox.setPrefSize(550, 400);

        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Search by client name or type (e.g. Auto)...");
        searchField.setStyle("-fx-background-color: #0f3460; -fx-text-fill: white; -fx-prompt-text-fill: #888;");

        TableView<Insurance> table = new TableView<>();
        table.setStyle("-fx-background-color: #16213e;");

        TableColumn<Insurance, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getType()));
        typeCol.setPrefWidth(100);

        TableColumn<Insurance, String> clientCol = new TableColumn<>("Client");
        clientCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getClientName()));
        clientCol.setPrefWidth(200);

        TableColumn<Insurance, Number> costCol = new TableColumn<>("Final Cost ($)");
        costCol.setCellValueFactory(cell -> new SimpleDoubleProperty(
                Math.round(cell.getValue().calculateFinalCost() * 100.0) / 100.0));
        costCol.setPrefWidth(100);

        table.getColumns().addAll(typeCol, clientCol, costCol);

        javafx.collections.transformation.FilteredList<Insurance> filteredData =
                new javafx.collections.transformation.FilteredList<>(insuranceData, p -> true);
        table.setItems(filteredData);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(ins -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String lower = newVal.toLowerCase();
                return ins.getClientName().toLowerCase().contains(lower) ||
                        ins.getType().toLowerCase().contains(lower);
            });
        });

        vbox.getChildren().addAll(searchField, table);
        dialog.getDialogPane().setContent(vbox);

        javafx.scene.Node addButton = dialog.getDialogPane().lookupButton(addBtnType);
        addButton.setDisable(true);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            addButton.setDisable(newVal == null);
        });

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addBtnType) {
                return table.getSelectionModel().getSelectedItem();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(selectedInsurance -> {
            try {
                derivativeService.addObligationToDerivative(selectedDerivative.getId(), selectedInsurance.getId());
                loadDerivatives();
                Derivative refreshed = derivativeService.getDerivativeById(selectedDerivative.getId());
                loadObligationsForDerivative(refreshed);
                setStatus("➕ Insurance added to derivative: " + selectedDerivative.getName());
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add obligation: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleRemoveObligation() {
        Derivative selectedDerivative = derivativesList.getSelectionModel().getSelectedItem();
        Insurance selectedObligation = obligationsTable.getSelectionModel().getSelectedItem();
        if (selectedDerivative == null || selectedObligation == null) {
            showAlert(Alert.AlertType.WARNING, "Selection Required",
                    "Please select a derivative and an obligation to remove.");
            return;
        }
        try {
            derivativeService.removeObligationFromDerivative(
                    selectedDerivative.getId(), selectedObligation.getId());
            loadDerivatives();
            Derivative refreshed = derivativeService.getDerivativeById(selectedDerivative.getId());
            loadObligationsForDerivative(refreshed);
            setStatus("➖ Obligation removed from: " + selectedDerivative.getName());
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to remove obligation: " + e.getMessage());
        }
    }

    @FXML
    private void handleSortByRisk() {
        Derivative selected = derivativesList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a derivative first.");
            return;
        }
        Derivative sorted = derivativeService.sortObligationsByRisk(selected.getId());
        obligationsData.setAll(sorted.getObligations());
        setStatus("⬇️ Obligations sorted by descending risk");
    }

    @FXML
    private void handleSearchByCostRange() {
        Derivative selected = derivativesList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a derivative first.");
            return;
        }
        try {
            double min = Double.parseDouble(minCostField.getText().trim());
            double max = Double.parseDouble(maxCostField.getText().trim());
            List<Insurance> found = derivativeService.findObligationsByCostRange(selected.getId(), min, max);
            obligationsData.setAll(found);
            setStatus(String.format("🔍 Found %d obligations in range [%.2f, %.2f]", found.size(), min, max));
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input", "Please enter valid numeric cost range values.");
        } catch (ValidationException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", e.getMessage());
        }
    }


    private void loadInsurances() {
        insuranceData.setAll(insuranceService.getAllInsurances());
    }

    private void loadDerivatives() {
        derivativesData.setAll(derivativeService.getAllDerivatives());
        derivativesList.setItems(derivativesData);
    }

    private void loadObligationsForDerivative(Derivative derivative) {
        if (derivative == null) {
            obligationsData.clear();
            updateDerivativeStats(null);
            return;
        }
        obligationsData.setAll(derivative.getObligations());
        updateDerivativeStats(derivative);
    }

    private void updateDerivativeStats(Derivative derivative) {
        if (derivative == null) {
            totalValueLabel.setText("Total Value: —");
            obligationsCountLabel.setText("Obligations: —");
        } else {
            totalValueLabel.setText(String.format("Total Value: $%.2f", derivative.calculateTotalValue()));
            obligationsCountLabel.setText("Obligations: " + derivative.getObligations().size());
        }
    }


    private void populateFormFromInsurance(Insurance ins) {
        if (ins == null) return;
        selectedInsurance = ins;
        insuranceTypeCombo.setValue(ins.getType());
        clientsData.stream()
                .filter(c -> c.getId().equals(ins.getClientId()))
                .findFirst()
                .ifPresent(c -> clientCombo.setValue(c));
        baseCostField.setText(String.valueOf(ins.getBaseCost()));
        baseRiskField.setText(String.valueOf(ins.getBaseRiskLevel()));
        coverageAmountField.setText(String.valueOf(ins.getCoverageAmount()));
        deductibleField.setText(String.valueOf(ins.getDeductible()));
        startDatePicker.setValue(ins.getStartDate());
        endDatePicker.setValue(ins.getEndDate());
        statusCombo.setValue(ins.getStatus());
        rebuildTypeSpecificFields();
        populateTypeSpecificFields(ins);
    }

    private void rebuildTypeSpecificFields() {
        typeSpecificFieldsBox.getChildren().clear();
        String type = insuranceTypeCombo.getValue();
        if (type == null) return;

        String fieldStyle = "-fx-background-color: #0f3460; -fx-text-fill: white;";
        Label addonsTitle = label("Додаткові опції:");
        addonsTitle.setStyle("-fx-text-fill: #ff4a5a; -fx-font-weight: bold; -fx-padding: 10 0 0 0;");

        switch (type) {
            case "Auto" -> {
                typeSpecificFieldsBox.getChildren().addAll(
                        label("Engine Volume (L):"), field("autoEngineVolume", fieldStyle),
                        label("Driver Experience (years):"), field("autoExperience", fieldStyle),
                        checkBox("autoAccidents", "Has Accidents History"),
                        addonsTitle,
                        checkBox("addonTowing", "Безкоштовний евакуатор"),
                        checkBox("addonRental", "Підмінне авто"));
            }
            case "Health" -> {
                typeSpecificFieldsBox.getChildren().addAll(
                        label("Age:"), field("healthAge", fieldStyle),
                        label("Chronic Diseases Count:"), field("healthChronic", fieldStyle),
                        checkBox("healthSmoker", "Is Smoker"),
                        addonsTitle,
                        checkBox("addonDental", "Стоматологія"),
                        checkBox("addonMeds", "Покриття медикаментів"));
            }
            case "Property" -> {
                typeSpecificFieldsBox.getChildren().addAll(
                        label("Property Value ($):"), field("propValue", fieldStyle),
                        label("Build Year:"), field("propBuildYear", fieldStyle),
                        checkBox("propFireAlarm", "Has Fire Alarm"),
                        addonsTitle,
                        checkBox("addonFlood", "Захист від затоплення"),
                        checkBox("addonLiability", "Відповідальність перед сусідами"),
                        checkBox("addonBurglary", "Крадіжка зі зломом"),
                        checkBox("addonDisaster", "Стихійні лиха"));
            }
            case "Travel" -> {
                typeSpecificFieldsBox.getChildren().addAll(
                        label("Travel Days:"), field("travelDays", fieldStyle),
                        label("Country Risk Factor (0.0-1.0):"), field("travelRisk", fieldStyle),
                        checkBox("travelExtreme", "Includes Extreme Sports"),
                        addonsTitle,
                        checkBox("addonBaggage", "Втрата або затримка багажу"));
            }
            case "Life" -> {
                typeSpecificFieldsBox.getChildren().addAll(
                        label("Age of Insured:"), field("lifeAge", fieldStyle),
                        label("Beneficiary Name:"), field("lifeBeneficiary", fieldStyle),
                        addonsTitle,
                        checkBox("addonIllness", "Критичні захворювання"),
                        checkBox("addonDisability", "Виплата при інвалідності"),
                        checkBox("addonDoubleAccident", "Подвійна виплата при ДТП"));
            }
        }
    }

    private void populateTypeSpecificFields(Insurance ins) {
        if (ins instanceof AutoInsurance auto) {
            setFieldValue("autoEngineVolume", String.valueOf(auto.getEngineVolume()));
            setFieldValue("autoExperience", String.valueOf(auto.getDriverExperience()));
            setCheckBox("autoAccidents", auto.isHasAccidentsHistory());

            setCheckBox("addonTowing", ins.getAddons().contains("Безкоштовний евакуатор"));
            setCheckBox("addonRental", ins.getAddons().contains("Підмінне авто"));

        } else if (ins instanceof HealthInsurance health) {
            setFieldValue("healthAge", String.valueOf(health.getAge()));
            setFieldValue("healthChronic", String.valueOf(health.getChronicDiseasesCount()));
            setCheckBox("healthSmoker", health.isSmoker());

            setCheckBox("addonDental", ins.getAddons().contains("Стоматологія"));
            setCheckBox("addonMeds", ins.getAddons().contains("Покриття медикаментів"));

        } else if (ins instanceof PropertyInsurance prop) {
            setFieldValue("propValue", String.valueOf(prop.getPropertyValue()));
            setFieldValue("propBuildYear", String.valueOf(prop.getBuildYear()));
            setCheckBox("propFireAlarm", prop.isHasFireAlarm());

            setCheckBox("addonFlood", ins.getAddons().contains("Захист від затоплення"));
            setCheckBox("addonLiability", ins.getAddons().contains("Відповідальність перед сусідами"));
            setCheckBox("addonBurglary", ins.getAddons().contains("Крадіжка зі зломом"));
            setCheckBox("addonDisaster", ins.getAddons().contains("Стихійні лиха"));

        } else if (ins instanceof TravelInsurance travel) {
            setFieldValue("travelDays", String.valueOf(travel.getTravelDays()));
            setFieldValue("travelRisk", String.valueOf(travel.getCountryRiskFactor()));
            setCheckBox("travelExtreme", travel.isIncludesExtremeSports());

            setCheckBox("addonBaggage", ins.getAddons().contains("Втрата або затримка багажу"));

        } else if (ins instanceof LifeInsurance life) {
            setFieldValue("lifeAge", String.valueOf(life.getAgeOfInsured()));
            setFieldValue("lifeBeneficiary", life.getBeneficiaryName());

            setCheckBox("addonIllness", ins.getAddons().contains("Критичні захворювання"));
            setCheckBox("addonDisability", ins.getAddons().contains("Виплата при інвалідності"));
            setCheckBox("addonDoubleAccident", ins.getAddons().contains("Подвійна виплата при ДТП"));
        }
    }

    private Insurance buildInsuranceFromForm() {
        String type = insuranceTypeCombo.getValue();
        if (type == null) throw new ValidationException("type", "Insurance type must be selected");

        Client selectedClient = clientCombo.getValue();
        if (selectedClient == null) throw new ValidationException("Client", "Please select a client");

        String clientId = selectedClient.getId();
        String clientName = selectedClient.getName();
        double baseCost = parseDouble(baseCostField.getText(), "Base Cost");
        double baseRisk = parseDouble(baseRiskField.getText(), "Base Risk Level");

        double coverageAmount = parseDouble(coverageAmountField.getText(), "Coverage Amount");
        double deductible = parseDouble(deductibleField.getText(), "Deductible");

        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        InsuranceStatus status = statusCombo.getValue();

        if (startDate == null) throw new ValidationException("Start Date", "Start date must be selected");
        if (endDate == null) throw new ValidationException("End Date", "End date must be selected");
        if (endDate.isBefore(startDate)) throw new ValidationException("Dates", "End date cannot be before start date");

        if (status == null) {
            status = InsuranceStatus.ACTIVE;
        }

        Insurance insurance = switch (type) {
            case "Auto" -> new AutoInsurance(null, clientId, clientName, baseCost, baseRisk, coverageAmount, deductible,
                    startDate, endDate, status,
                    parseDouble(getFieldValue("autoEngineVolume"), "Engine Volume"),
                    (int) parseDouble(getFieldValue("autoExperience"), "Driver Experience"),
                    getCheckBox("autoAccidents"));
            case "Health" ->
                    new HealthInsurance(null, clientId, clientName, baseCost, baseRisk, coverageAmount, deductible,
                            startDate, endDate, status,
                            (int) parseDouble(getFieldValue("healthAge"), "Age"),
                            (int) parseDouble(getFieldValue("healthChronic"), "Chronic Diseases"),
                            getCheckBox("healthSmoker"));
            case "Property" ->
                    new PropertyInsurance(null, clientId, clientName, baseCost, baseRisk, coverageAmount, deductible,
                            startDate, endDate, status,
                            parseDouble(getFieldValue("propValue"), "Property Value"),
                            (int) parseDouble(getFieldValue("propBuildYear"), "Build Year"),
                            getCheckBox("propFireAlarm"));
            case "Travel" ->
                    new TravelInsurance(null, clientId, clientName, baseCost, baseRisk, coverageAmount, deductible,
                            startDate, endDate, status,
                            (int) parseDouble(getFieldValue("travelDays"), "Travel Days"),
                            parseDouble(getFieldValue("travelRisk"), "Country Risk Factor"),
                            getCheckBox("travelExtreme"));
            case "Life" -> new LifeInsurance(null, clientId, clientName, baseCost, baseRisk, coverageAmount, deductible,
                    startDate, endDate, status,
                    (int) parseDouble(getFieldValue("lifeAge"), "Age of Insured"),
                    getFieldValue("lifeBeneficiary"));
            default -> throw new ValidationException("type", "Unknown insurance type: " + type);
        };

        List<String> selectedAddons = new java.util.ArrayList<>();
        if ("Auto".equals(type)) {
            if (getCheckBox("addonTowing")) selectedAddons.add("Безкоштовний евакуатор");
            if (getCheckBox("addonRental")) selectedAddons.add("Підмінне авто");
        } else if ("Health".equals(type)) {
            if (getCheckBox("addonDental")) selectedAddons.add("Стоматологія");
            if (getCheckBox("addonMeds")) selectedAddons.add("Покриття медикаментів");
        } else if ("Property".equals(type)) {
            if (getCheckBox("addonFlood")) selectedAddons.add("Захист від затоплення");
            if (getCheckBox("addonLiability")) selectedAddons.add("Відповідальність перед сусідами");
            if (getCheckBox("addonBurglary")) selectedAddons.add("Крадіжка зі зломом");
            if (getCheckBox("addonDisaster")) selectedAddons.add("Стихійні лиха");
        } else if ("Travel".equals(type)) {
            if (getCheckBox("addonBaggage")) selectedAddons.add("Втрата або затримка багажу");
        } else if ("Life".equals(type)) {
            if (getCheckBox("addonIllness")) selectedAddons.add("Критичні захворювання");
            if (getCheckBox("addonDisability")) selectedAddons.add("Виплата при інвалідності");
            if (getCheckBox("addonDoubleAccident")) selectedAddons.add("Подвійна виплата при ДТП");
        }

        insurance.setAddons(selectedAddons);

        return insurance;
    }

    private Label label(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #c0c0c0;");
        return l;
    }

    private TextField field(String id, String style) {
        TextField tf = new TextField();
        tf.setId(id);
        tf.setStyle(style);
        return tf;
    }

    private CheckBox checkBox(String id, String label) {
        CheckBox cb = new CheckBox(label);
        cb.setId(id);
        cb.setStyle("-fx-text-fill: #c0c0c0;");
        return cb;
    }

    private String getFieldValue(String id) {
        return typeSpecificFieldsBox.lookupAll("#" + id).stream()
                .filter(n -> n instanceof TextField)
                .map(n -> ((TextField) n).getText().trim())
                .findFirst().orElse("");
    }

    private void setFieldValue(String id, String value) {
        typeSpecificFieldsBox.lookupAll("#" + id).stream()
                .filter(n -> n instanceof TextField)
                .forEach(n -> ((TextField) n).setText(value));
    }

    private boolean getCheckBox(String id) {
        return typeSpecificFieldsBox.lookupAll("#" + id).stream()
                .filter(n -> n instanceof CheckBox)
                .map(n -> ((CheckBox) n).isSelected())
                .findFirst().orElse(false);
    }

    private void setCheckBox(String id, boolean value) {
        typeSpecificFieldsBox.lookupAll("#" + id).stream()
                .filter(n -> n instanceof CheckBox)
                .forEach(n -> ((CheckBox) n).setSelected(value));
    }

    private double parseDouble(String text, String fieldName) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(fieldName, "must be a valid number");
        }
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
        bottomStatusLabel.setText(message);
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

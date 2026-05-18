package com.insurance.ui;

import com.insurance.MainApp;
import com.insurance.model.Client;
import com.insurance.model.Derivative;
import com.insurance.model.Insurance;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(ApplicationExtension.class)
class MainAppUITest {

    private final String TEST_PHONE = "0997778899";
    private final String TEST_CLIENT_NAME = "Automated E2E Client";
    private final String TEST_DERIVATIVE_NAME = "Automated E2E Package";

    @Start
    void start(Stage stage) throws Exception {
        new MainApp().start(stage);
    }

    @Test
    @DisplayName("UI Test 1: Application launches and shows the Insurance tab")
    void applicationLaunches_insuranceTabVisible(FxRobot robot) {
        assertDoesNotThrow(() -> robot.lookup("#addInsuranceBtn").query());
        assertDoesNotThrow(() -> robot.lookup("#insuranceTable").query());
    }

    @Test
    @DisplayName("UI Test 2: Full End-to-End Lifecycle (Create -> Add -> Delete)")
    void fullLifecycle_E2ETest(FxRobot robot) {
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("📋 Insurance Policies");

        TableView<Insurance> insTable = robot.lookup("#insuranceTable").queryTableView();
        int initialInsCount = insTable.getItems().size();

        robot.interact(() -> robot.lookup("#insuranceTypeCombo").queryComboBox().setValue("Life"));

        robot.clickOn("➕");
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn("#dialogNameField").write(TEST_CLIENT_NAME);
        robot.clickOn("#dialogPhoneField").write(TEST_PHONE);
        robot.clickOn("#dialogEmailField").write("e2e@test.com");
        robot.clickOn("Save");
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("#baseCostField").write("750.0");
        robot.clickOn("#baseRiskField").write("0.25");
        robot.clickOn("#coverageAmountField").write("50000");
        robot.clickOn("#deductibleField").write("0");

        robot.interact(() -> {
            robot.lookup("#startDatePicker").queryAs(DatePicker.class).setValue(LocalDate.now());
            robot.lookup("#endDatePicker").queryAs(DatePicker.class).setValue(LocalDate.now().plusYears(1));
            robot.lookup("#lifeAge").queryAs(TextField.class).setText("40");
            robot.lookup("#lifeBeneficiary").queryAs(TextField.class).setText("John Doe");
            robot.lookup("#addInsuranceBtn").queryButton().fire();
        });
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(initialInsCount + 1, insTable.getItems().size(), "Step 1 Failed: Insurance not added");

        robot.clickOn("📦 Derivatives");
        WaitForAsyncUtils.waitForFxEvents();

        ListView<Derivative> derList = robot.lookup("#derivativesList").queryListView();
        int initialDerCount = derList.getItems().size();

        robot.clickOn("#derivativeNameField").write(TEST_DERIVATIVE_NAME);
        robot.clickOn("#createDerivativeBtn");
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(initialDerCount + 1, derList.getItems().size(), "Step 2 Failed: Derivative not added");

        robot.interact(() -> {
            insTable.getSelectionModel().select(0);
            robot.lookup("#baseCostField").queryAs(TextField.class).setText("888.8");
            robot.lookup("#updateInsuranceBtn").queryButton().fire();
        });
        WaitForAsyncUtils.waitForFxEvents();

        robot.interact(() -> {
            Derivative d = derList.getItems().stream()
                    .filter(x -> x.getName().equals(TEST_DERIVATIVE_NAME))
                    .findFirst().orElse(null);
            derList.getSelectionModel().select(d);
        });
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("➕ Select & Add Insurance");
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("🔍 Search by client name or type (e.g. Auto)...");
        robot.write(TEST_CLIENT_NAME);
        WaitForAsyncUtils.waitForFxEvents();

        robot.interact(() -> {
            DialogPane dialogPane = robot.lookup(".dialog-pane").queryAs(DialogPane.class);
            TableView<Insurance> dialogTable = robot.from(dialogPane).lookup(".table-view").queryTableView();

            Insurance targetIns = dialogTable.getItems().stream()
                    .filter(x -> x.getClientName().contains(TEST_CLIENT_NAME))
                    .findFirst().orElse(null);
            dialogTable.getSelectionModel().select(targetIns);
        });
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("Add");
        WaitForAsyncUtils.waitForFxEvents();

        TableView<?> obTable = robot.lookup("#obligationsTable").queryTableView();
        assertEquals(1, obTable.getItems().size(), "Step 3 Failed: Obligation not added to derivative");

        robot.interact(() -> {
            Derivative d = derList.getItems().stream()
                    .filter(x -> x.getName().equals(TEST_DERIVATIVE_NAME))
                    .findFirst().orElse(null);
            derList.getSelectionModel().select(d);
        });
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("#minCostField").write("0");
        robot.clickOn("#maxCostField").write("9999");
        robot.interact(() -> robot.lookup("#searchCostBtn").queryButton().fire());
        WaitForAsyncUtils.waitForFxEvents();

        robot.interact(() -> {
            obTable.getSelectionModel().select(0);
            robot.lookup("#removeObligationBtn").queryButton().fire();
        });
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("📋 Insurance Policies");
        WaitForAsyncUtils.waitForFxEvents();

        robot.interact(() -> {
            Insurance target = insTable.getItems().stream()
                    .filter(x -> x.getClientName().contains(TEST_CLIENT_NAME))
                    .findFirst().orElse(null);
            insTable.getSelectionModel().select(target);
            robot.lookup("#deleteInsuranceBtn").queryButton().fire();
        });
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(initialInsCount, insTable.getItems().size(), "Step 4 Failed: Insurance not deleted");

        robot.clickOn("📦 Derivatives");
        WaitForAsyncUtils.waitForFxEvents();

        robot.interact(() -> {
            Derivative d = derList.getItems().stream()
                    .filter(x -> x.getName().equals(TEST_DERIVATIVE_NAME))
                    .findFirst().orElse(null);
            derList.getSelectionModel().select(d);
            robot.lookup("#deleteDerivativeBtn").queryButton().fire();
        });
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals(initialDerCount, derList.getItems().size(), "Step 5 Failed: Derivative not deleted");

        robot.clickOn("👥 Clients");
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("#clientNameInput").write("Tab Client");
        robot.clickOn("#clientPhoneInput").write("111222");
        robot.interact(() -> robot.lookup("➕ Add").queryButton().fire());
        WaitForAsyncUtils.waitForFxEvents();

        TableView<Client> clientsTable = robot.lookup("#clientsTable").queryTableView();

        robot.interact(() -> {
            Client newTabClient = clientsTable.getItems().stream()
                    .filter(c -> c.getName().equals("Tab Client"))
                    .findFirst().orElse(null);
            clientsTable.getSelectionModel().select(newTabClient);
            robot.lookup("#clientNameInput").queryAs(TextField.class).setText("Updated Tab Client");
            robot.lookup("✏️ Update").queryButton().fire();
        });
        WaitForAsyncUtils.waitForFxEvents();

        robot.interact(() -> {
            Client target1 = clientsTable.getItems().stream().filter(x -> x.getPhone().equals(TEST_PHONE)).findFirst().orElse(null);
            if (target1 != null) {
                clientsTable.getSelectionModel().select(target1);
                robot.lookup("#deleteClientBtn").queryButton().fire();
            }

            Client target2 = clientsTable.getItems().stream().filter(x -> x.getName().equals("Updated Tab Client")).findFirst().orElse(null);
            if (target2 != null) {
                clientsTable.getSelectionModel().select(target2);
                robot.lookup("#deleteClientBtn").queryButton().fire();
            }
        });
        WaitForAsyncUtils.waitForFxEvents();
    }

    @Test
    @DisplayName("UI Test 3: Coverage for Alerts, Validation Errors, and Missing Selections")
    void coverage_AlertsAndValidations(FxRobot robot) {
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("📋 Insurance Policies");
        WaitForAsyncUtils.waitForFxEvents();

        javafx.application.Platform.runLater(() -> robot.lookup("#addInsuranceBtn").queryButton().fire());
        try { Thread.sleep(500); } catch(Exception e){}
        robot.clickOn("OK");

        javafx.application.Platform.runLater(() -> robot.lookup("#updateInsuranceBtn").queryButton().fire());
        try { Thread.sleep(500); } catch(Exception e){}
        robot.clickOn("OK");

        robot.interact(() -> {
            robot.lookup("#filterTypeCombo").queryComboBox().setValue("Auto");
            robot.lookup("#filterStatusCombo").queryComboBox().setValue(com.insurance.model.InsuranceStatus.ACTIVE);
            robot.lookup("#filterMinCost").queryAs(TextField.class).setText("100");
            robot.lookup("#filterMaxCost").queryAs(TextField.class).setText("1000");
        });
        robot.clickOn("🔍 Filter");
        robot.clickOn("❌ Clear");
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("👥 Clients");
        WaitForAsyncUtils.waitForFxEvents();

        robot.interact(() -> robot.lookup("#clientNameInput").queryAs(TextField.class).setText(""));
        javafx.application.Platform.runLater(() -> robot.lookup("➕ Add").queryButton().fire());
        try { Thread.sleep(500); } catch(Exception e){}
        robot.clickOn("OK");

        javafx.application.Platform.runLater(() -> robot.lookup("✏️ Update").queryButton().fire());
        try { Thread.sleep(500); } catch(Exception e){}
        robot.clickOn("OK");

        robot.interact(() -> {
            TableView<?> clientsTable = robot.lookup("#clientsTable").queryTableView();
            if (!clientsTable.getItems().isEmpty()) clientsTable.getSelectionModel().select(0);
        });
        javafx.application.Platform.runLater(() -> robot.lookup("✏️ Update").queryButton().fire());
        try { Thread.sleep(500); } catch(Exception e){}
        robot.clickOn("OK");

        robot.clickOn("📦 Derivatives");
        WaitForAsyncUtils.waitForFxEvents();

        javafx.application.Platform.runLater(() -> robot.lookup("#sortByRiskBtn").queryButton().fire());
        try { Thread.sleep(500); } catch(Exception e){}
        robot.clickOn("OK");

        javafx.application.Platform.runLater(() -> robot.lookup("#searchCostBtn").queryButton().fire());
        try { Thread.sleep(500); } catch(Exception e){}
        robot.clickOn("OK");

        robot.interact(() -> {
            javafx.scene.control.ListView<Derivative> derList = robot.lookup("#derivativesList").queryListView();
            if (!derList.getItems().isEmpty()) {
                derList.getSelectionModel().select(0);
            }
        });
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("#minCostField").write("5000");
        robot.clickOn("#maxCostField").write("100");
        javafx.application.Platform.runLater(() -> robot.lookup("#searchCostBtn").queryButton().fire());
        try { Thread.sleep(500); } catch(Exception e){}
        robot.clickOn("OK");

        robot.clickOn("#minCostField").eraseText(10).write("abc");
        javafx.application.Platform.runLater(() -> robot.lookup("#searchCostBtn").queryButton().fire());
        try { Thread.sleep(500); } catch(Exception e){}
        robot.clickOn("OK");

        javafx.application.Platform.runLater(() -> robot.lookup("#removeObligationBtn").queryButton().fire());
        try { Thread.sleep(500); } catch(Exception e){}
        robot.clickOn("OK");
    }

    @Test
    @DisplayName("UI Test 4: Coverage for Auto, Health, Property, and Travel types with full database cleanup")
    void coverage_AllInsuranceTypes(FxRobot robot) {
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn("📋 Insurance Policies");
        WaitForAsyncUtils.waitForFxEvents();

        String randomId = java.util.UUID.randomUUID().toString().substring(0, 5);
        String TEST_COV_CLIENT = "CleanCov Client " + randomId;
        String TEST_COV_PHONE = "099" + randomId;

        robot.clickOn("➕");
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn("#dialogNameField").write(TEST_COV_CLIENT);
        robot.clickOn("#dialogPhoneField").write(TEST_COV_PHONE);
        robot.clickOn("#dialogEmailField").write("cov@test.com");
        robot.clickOn("Save");
        WaitForAsyncUtils.waitForFxEvents();

        String[] types = {"Auto", "Health", "Property", "Travel"};

        for (String type : types) {
            robot.interact(() -> {
                ComboBox<com.insurance.model.Client> cc = robot.lookup("#clientCombo").queryComboBox();

                com.insurance.model.Client targetClient = cc.getItems().stream()
                        .filter(c -> c.getName().equals(TEST_COV_CLIENT))
                        .findFirst().orElse(null);
                cc.setValue(targetClient);

                robot.lookup("#insuranceTypeCombo").queryComboBox().setValue(type);
                robot.lookup("#baseCostField").queryAs(TextField.class).setText("500");
                robot.lookup("#baseRiskField").queryAs(TextField.class).setText("0.1");
                robot.lookup("#coverageAmountField").queryAs(TextField.class).setText("1000");
                robot.lookup("#deductibleField").queryAs(TextField.class).setText("100");
                robot.lookup("#startDatePicker").queryAs(DatePicker.class).setValue(LocalDate.now());
                robot.lookup("#endDatePicker").queryAs(DatePicker.class).setValue(LocalDate.now().plusYears(1));
            });
            WaitForAsyncUtils.waitForFxEvents();

            robot.interact(() -> {
                switch(type) {
                    case "Auto":
                        robot.lookup("#autoEngineVolume").queryAs(TextField.class).setText("2.0");
                        robot.lookup("#autoExperience").queryAs(TextField.class).setText("5");
                        robot.lookup("#autoAccidents").queryAs(CheckBox.class).setSelected(true);
                        robot.lookup("#addonTowing").queryAs(CheckBox.class).setSelected(true);
                        break;
                    case "Health":
                        robot.lookup("#healthAge").queryAs(TextField.class).setText("30");
                        robot.lookup("#healthChronic").queryAs(TextField.class).setText("0");
                        robot.lookup("#addonDental").queryAs(CheckBox.class).setSelected(true);
                        break;
                    case "Property":
                        robot.lookup("#propValue").queryAs(TextField.class).setText("100000");
                        robot.lookup("#propBuildYear").queryAs(TextField.class).setText("2000");
                        robot.lookup("#addonFlood").queryAs(CheckBox.class).setSelected(true);
                        break;
                    case "Travel":
                        robot.lookup("#travelDays").queryAs(TextField.class).setText("14");
                        robot.lookup("#travelRisk").queryAs(TextField.class).setText("0.5");
                        robot.lookup("#addonBaggage").queryAs(CheckBox.class).setSelected(true);
                        break;
                }
                robot.lookup("#addInsuranceBtn").queryButton().fire();
            });
            WaitForAsyncUtils.waitForFxEvents();
        }

        robot.interact(() -> {
            TableView<Insurance> table = robot.lookup("#insuranceTable").queryTableView();
            for (Insurance ins : table.getItems()) {
                if (ins.getClientName() != null && ins.getClientName().equals(TEST_COV_CLIENT)) {
                    table.getSelectionModel().select(ins);
                }
            }
        });
        WaitForAsyncUtils.waitForFxEvents();

        java.util.concurrent.atomic.AtomicBoolean internalRecordsLeft = new java.util.concurrent.atomic.AtomicBoolean(true);

        while (internalRecordsLeft.get()) {
            robot.interact(() -> {
                TableView<Insurance> table = robot.lookup("#insuranceTable").queryTableView();
                Insurance target = table.getItems().stream()
                        .filter(x -> x.getClientName().contains(TEST_COV_CLIENT))
                        .findFirst().orElse(null);

                if (target != null) {
                    table.getSelectionModel().select(target);
                    robot.lookup("#deleteInsuranceBtn").queryButton().fire();
                    internalRecordsLeft.set(true);
                } else {
                    internalRecordsLeft.set(false);
                }
            });
            WaitForAsyncUtils.waitForFxEvents();
        }

        robot.clickOn("👥 Clients");
        WaitForAsyncUtils.waitForFxEvents();

        robot.interact(() -> {
            TableView<com.insurance.model.Client> clientsTable = robot.lookup("#clientsTable").queryTableView();
            com.insurance.model.Client target = clientsTable.getItems().stream()
                    .filter(x -> x.getPhone().equals(TEST_COV_PHONE))
                    .findFirst().orElse(null);
            if (target != null) {
                clientsTable.getSelectionModel().select(target);
                robot.lookup("#deleteClientBtn").queryButton().fire();
            }
        });
        WaitForAsyncUtils.waitForFxEvents();
    }

    @Test
    @DisplayName("UI Test 5: Client ComboBox Search text listener")
    void coverage_ClientComboSearch(FxRobot robot) {
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn("📋 Insurance Policies");

        robot.clickOn("#clientCombo");
        robot.write("NonExistentXYZ");
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn("#clientCombo").eraseText(20).write("099");
        WaitForAsyncUtils.waitForFxEvents();
    }
}
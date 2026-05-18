package com.insurance;

import com.insurance.util.DatabaseConnectionManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MainApp extends Application {

    private static final Logger logger = LoggerFactory.getLogger(MainApp.class);

    @Override
    public void start(Stage primaryStage) throws Exception {
        logger.info("Starting Insurance Derivative Manager...");

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/main.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 720);

        primaryStage.setTitle("🛡 Insurance Derivative Manager");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        primaryStage.setOnCloseRequest(event -> {
            logger.info("Application closing — releasing database connection");
            DatabaseConnectionManager.getInstance().closeConnection();
        });

        primaryStage.show();
        logger.info("Application started successfully");
    }

    @Override
    public void stop() throws Exception {
        logger.info("Application stopping...");
        DatabaseConnectionManager.getInstance().closeConnection();
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
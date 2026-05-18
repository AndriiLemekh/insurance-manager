package com.insurance.util;

import com.insurance.exception.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnectionManager {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnectionManager.class);

    private static final String DB_URL = "jdbc:sqlite:insurance_data.db";

    private static DatabaseConnectionManager instance;

    private Connection connection;

    private DatabaseConnectionManager() {
        initConnection();
        createTables();
    }

    public static synchronized DatabaseConnectionManager getInstance() {
        if (instance == null) {
            instance = new DatabaseConnectionManager();
        }
        return instance;
    }

    private void initConnection() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA journal_mode=WAL;");
            }
            logger.info("Connected to SQLite database at: {}", DB_URL);
        } catch (SQLException e) {
            logger.error("Failed to open SQLite connection", e);
            throw new DatabaseException("Cannot connect to database: " + DB_URL, e);
        }
    }

    private void createTables() {
        String createClientTable = """
                CREATE TABLE IF NOT EXISTS client (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    phone TEXT,
                    email TEXT
                );
                """;

        String createInsuranceTable = """
                CREATE TABLE IF NOT EXISTS insurance (
                    id               TEXT PRIMARY KEY,
                    insurance_type   TEXT NOT NULL,
                    client_id        TEXT NOT NULL,
                    base_cost        REAL NOT NULL,
                    base_risk_level  REAL NOT NULL,
                    coverage_amount REAL NOT NULL,
                    deductible REAL NOT NULL,
                    start_date TEXT NOT NULL,
                    end_date TEXT NOT NULL,
                    status TEXT NOT NULL, 
                    addons TEXT,
                    engine_volume       REAL,
                    driver_experience   INTEGER,
                    has_accidents       INTEGER,
                    age                 INTEGER,
                    chronic_diseases    INTEGER,
                    is_smoker           INTEGER,
                    property_value      REAL,
                    build_year          INTEGER,
                    has_fire_alarm      INTEGER,
                    travel_days         INTEGER,
                    country_risk_factor REAL,
                    includes_extreme    INTEGER,
                    age_of_insured      INTEGER,
                    beneficiary_name TEXT,
                    
                    FOREIGN KEY (client_id) REFERENCES client(id)
                );
                """;

        String createDerivativeTable = """
                CREATE TABLE IF NOT EXISTS derivative (
                    id   TEXT PRIMARY KEY,
                    name TEXT NOT NULL
                );
                """;

        String createDerivativeObligationsTable = """
                CREATE TABLE IF NOT EXISTS derivative_obligations (
                    derivative_id  TEXT NOT NULL,
                    insurance_id   TEXT NOT NULL,
                    PRIMARY KEY (derivative_id, insurance_id),
                    FOREIGN KEY (derivative_id) REFERENCES derivative(id) ON DELETE CASCADE,
                    FOREIGN KEY (insurance_id)  REFERENCES insurance(id)  ON DELETE CASCADE
                );
                """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createClientTable);
            stmt.execute(createInsuranceTable);
            stmt.execute(createDerivativeTable);
            stmt.execute(createDerivativeObligationsTable);
            logger.info("Database tables verified/created successfully");
        } catch (SQLException e) {
            logger.error("Failed to create database tables", e);
            throw new DatabaseException("Cannot create database schema", e);
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                logger.warn("Database connection was closed — reconnecting");
                initConnection();
            }
        } catch (SQLException e) {
            logger.error("Cannot check connection state", e);
        }
        return connection;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed");
            }
        } catch (SQLException e) {
            logger.error("Error closing database connection", e);
        }
    }
}

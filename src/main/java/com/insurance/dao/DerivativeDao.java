package com.insurance.dao;

import com.insurance.exception.DatabaseException;
import com.insurance.model.Derivative;
import com.insurance.model.Insurance;
import com.insurance.util.DatabaseConnectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DerivativeDao {

    private static final Logger logger = LoggerFactory.getLogger(DerivativeDao.class);

    private final DatabaseConnectionManager dbManager;
    private final InsuranceDao insuranceDao;

    public DerivativeDao(DatabaseConnectionManager dbManager, InsuranceDao insuranceDao) {
        this.dbManager = dbManager;
        this.insuranceDao = insuranceDao;
    }

    public void save(Derivative derivative) {
        String sql = "INSERT INTO derivative (id, name) VALUES (?, ?)";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, derivative.getId());
            ps.setString(2, derivative.getName());
            ps.executeUpdate();
            saveObligationLinks(derivative);
            logger.info("Saved derivative: {}", derivative.getName());
        } catch (SQLException e) {
            logger.error("Failed to save derivative: {}", derivative.getName(), e);
            throw new DatabaseException("Failed to save derivative", e);
        }
    }


    private void saveObligationLinks(Derivative derivative) throws SQLException {
        String sql = "INSERT OR IGNORE INTO derivative_obligations (derivative_id, insurance_id) VALUES (?, ?)";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            for (Insurance ins : derivative.getObligations()) {
                ps.setString(1, derivative.getId());
                ps.setString(2, ins.getId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }


    public Optional<Derivative> findById(String id) {
        String sql = "SELECT * FROM derivative WHERE id = ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Derivative d = new Derivative(rs.getString("id"), rs.getString("name"));
                loadObligations(d);
                return Optional.of(d);
            }
        } catch (SQLException e) {
            logger.error("Failed to find derivative by id: {}", id, e);
            throw new DatabaseException("Failed to query derivative", e);
        }
        return Optional.empty();
    }

    public List<Derivative> findAll() {
        String sql = "SELECT * FROM derivative";
        List<Derivative> result = new ArrayList<>();
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Derivative d = new Derivative(rs.getString("id"), rs.getString("name"));
                loadObligations(d);
                result.add(d);
            }
            logger.info("Loaded {} derivatives from database", result.size());
        } catch (SQLException e) {
            logger.error("Failed to load all derivatives", e);
            throw new DatabaseException("Failed to load derivatives", e);
        }
        return result;
    }

    private void loadObligations(Derivative derivative) throws SQLException {
        String sql = "SELECT insurance_id FROM derivative_obligations WHERE derivative_id = ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, derivative.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String insuranceId = rs.getString("insurance_id");
                insuranceDao.findById(insuranceId).ifPresent(derivative::addObligation);
            }
        }
    }


    public void update(Derivative derivative) {
        String sql = "UPDATE derivative SET name = ? WHERE id = ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, derivative.getName());
            ps.setString(2, derivative.getId());
            ps.executeUpdate();
            deleteObligationLinks(derivative.getId());
            saveObligationLinks(derivative);
            logger.info("Updated derivative: {}", derivative.getId());
        } catch (SQLException e) {
            logger.error("Failed to update derivative: {}", derivative.getId(), e);
            throw new DatabaseException("Failed to update derivative", e);
        }
    }

    public void delete(String id) {
        String sql = "DELETE FROM derivative WHERE id = ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            deleteObligationLinks(id);
            ps.setString(1, id);
            ps.executeUpdate();
            logger.info("Deleted derivative: {}", id);
        } catch (SQLException e) {
            logger.error("Failed to delete derivative: {}", id, e);
            throw new DatabaseException("Failed to delete derivative", e);
        }
    }

    public void addObligation(String derivativeId, String insuranceId) {
        String sql = "INSERT OR IGNORE INTO derivative_obligations (derivative_id, insurance_id) VALUES (?, ?)";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, derivativeId);
            ps.setString(2, insuranceId);
            ps.executeUpdate();
            logger.info("Added insurance {} to derivative {}", insuranceId, derivativeId);
        } catch (SQLException e) {
            logger.error("Failed to add obligation link", e);
            throw new DatabaseException("Failed to link insurance to derivative", e);
        }
    }

    public void removeObligation(String derivativeId, String insuranceId) {
        String sql = "DELETE FROM derivative_obligations WHERE derivative_id = ? AND insurance_id = ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, derivativeId);
            ps.setString(2, insuranceId);
            ps.executeUpdate();
            logger.info("Removed insurance {} from derivative {}", insuranceId, derivativeId);
        } catch (SQLException e) {
            logger.error("Failed to remove obligation link", e);
            throw new DatabaseException("Failed to unlink insurance from derivative", e);
        }
    }

    private void deleteObligationLinks(String derivativeId) throws SQLException {
        String sql = "DELETE FROM derivative_obligations WHERE derivative_id = ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, derivativeId);
            ps.executeUpdate();
        }
    }
}

package com.insurance.dao;

import com.insurance.exception.DatabaseException;
import com.insurance.model.*;
import com.insurance.util.DatabaseConnectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InsuranceDaoImpl implements InsuranceDao {

    private static final Logger logger = LoggerFactory.getLogger(InsuranceDaoImpl.class);

    private final DatabaseConnectionManager dbManager;

    public InsuranceDaoImpl(DatabaseConnectionManager dbManager) {
        this.dbManager = dbManager;
    }


    @Override
    public void save(Insurance insurance) {
        String sql = """
                INSERT INTO insurance (
                    id, insurance_type, client_id, base_cost, base_risk_level,
                    coverage_amount, deductible, start_date, end_date, status,
                    addons,
                    engine_volume, driver_experience, has_accidents,
                    age, chronic_diseases, is_smoker,
                    property_value, build_year, has_fire_alarm,
                    travel_days, country_risk_factor, includes_extreme,
                    age_of_insured,
                    beneficiary_name
                ) VALUES (?,?,?,?,?, ?,?, ?,?,?, ?, ?,?,?, ?,?,?, ?,?,?, ?,?,?, ?,?)
                """;

        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, insurance.getId());
            ps.setString(2, insurance.getType());
            ps.setString(3, insurance.getClientId());
            ps.setDouble(4, insurance.getBaseCost());
            ps.setDouble(5, insurance.getBaseRiskLevel());
            ps.setDouble(6, insurance.getCoverageAmount());
            ps.setDouble(7, insurance.getDeductible());
            ps.setString(8, insurance.getStartDate().toString());
            ps.setString(9, insurance.getEndDate().toString());
            ps.setString(10, insurance.getStatus().name());

            ps.setString(11, String.join(",", insurance.getAddons()));

            setTypeSpecificParams(ps, insurance);

            ps.executeUpdate();
            logger.info("Saved {} insurance for client: {}", insurance.getType(), insurance.getClientName());
        } catch (SQLException e) {
            logger.error("Failed to save insurance: {}", insurance.getId(), e);
            throw new DatabaseException("Failed to save insurance record", e);
        }
    }

    private void setTypeSpecificParams(PreparedStatement ps, Insurance insurance) throws SQLException {
        if (insurance instanceof AutoInsurance auto) {
            ps.setDouble(12, auto.getEngineVolume());
            ps.setInt(13, auto.getDriverExperience());
            ps.setInt(14, auto.isHasAccidentsHistory() ? 1 : 0);
            ps.setNull(15, Types.INTEGER);
            ps.setNull(16, Types.INTEGER);
            ps.setNull(17, Types.INTEGER);
            ps.setNull(18, Types.REAL);
            ps.setNull(19, Types.INTEGER);
            ps.setNull(20, Types.INTEGER);
            ps.setNull(21, Types.INTEGER);
            ps.setNull(22, Types.REAL);
            ps.setNull(23, Types.INTEGER);
            ps.setNull(24, Types.INTEGER);
            ps.setNull(25, Types.VARCHAR);

        } else if (insurance instanceof HealthInsurance health) {
            ps.setNull(12, Types.REAL);
            ps.setNull(13, Types.INTEGER);
            ps.setNull(14, Types.INTEGER);
            ps.setInt(15, health.getAge());
            ps.setInt(16, health.getChronicDiseasesCount());
            ps.setInt(17, health.isSmoker() ? 1 : 0);
            ps.setNull(18, Types.REAL);
            ps.setNull(19, Types.INTEGER);
            ps.setNull(20, Types.INTEGER);
            ps.setNull(21, Types.INTEGER);
            ps.setNull(22, Types.REAL);
            ps.setNull(23, Types.INTEGER);
            ps.setNull(24, Types.INTEGER);
            ps.setNull(25, Types.VARCHAR);

        } else if (insurance instanceof PropertyInsurance prop) {
            ps.setNull(12, Types.REAL);
            ps.setNull(13, Types.INTEGER);
            ps.setNull(14, Types.INTEGER);
            ps.setNull(15, Types.INTEGER);
            ps.setNull(16, Types.INTEGER);
            ps.setNull(17, Types.INTEGER);
            ps.setDouble(18, prop.getPropertyValue());
            ps.setInt(19, prop.getBuildYear());
            ps.setInt(20, prop.isHasFireAlarm() ? 1 : 0);
            ps.setNull(21, Types.INTEGER);
            ps.setNull(22, Types.REAL);
            ps.setNull(23, Types.INTEGER);
            ps.setNull(24, Types.INTEGER);
            ps.setNull(25, Types.VARCHAR);

        } else if (insurance instanceof TravelInsurance travel) {
            ps.setNull(12, Types.REAL);
            ps.setNull(13, Types.INTEGER);
            ps.setNull(14, Types.INTEGER);
            ps.setNull(15, Types.INTEGER);
            ps.setNull(16, Types.INTEGER);
            ps.setNull(17, Types.INTEGER);
            ps.setNull(18, Types.REAL);
            ps.setNull(19, Types.INTEGER);
            ps.setNull(20, Types.INTEGER);
            ps.setInt(21, travel.getTravelDays());
            ps.setDouble(22, travel.getCountryRiskFactor());
            ps.setInt(23, travel.isIncludesExtremeSports() ? 1 : 0);
            ps.setNull(24, Types.INTEGER);
            ps.setNull(25, Types.VARCHAR);

        } else if (insurance instanceof LifeInsurance life) {
            ps.setNull(12, Types.REAL);
            ps.setNull(13, Types.INTEGER);
            ps.setNull(14, Types.INTEGER);
            ps.setNull(15, Types.INTEGER);
            ps.setNull(16, Types.INTEGER);
            ps.setNull(17, Types.INTEGER);
            ps.setNull(18, Types.REAL);
            ps.setNull(19, Types.INTEGER);
            ps.setNull(20, Types.INTEGER);
            ps.setNull(21, Types.INTEGER);
            ps.setNull(22, Types.REAL);
            ps.setNull(23, Types.INTEGER);
            ps.setInt(24, life.getAgeOfInsured());
            ps.setString(25, life.getBeneficiaryName());
        }
    }

    @Override
    public Optional<Insurance> findById(String id) {
        String sql = "SELECT i.*, c.name || ' (' || c.phone || ')' as client_name " +
                "FROM insurance i LEFT JOIN client c ON i.client_id = c.id WHERE i.id = ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Failed to find insurance by id: {}", id, e);
            throw new DatabaseException("Failed to query insurance by id", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Insurance> findAll() {
        String sql = "SELECT i.*, c.name || ' (' || c.phone || ')' as client_name " +
                "FROM insurance i LEFT JOIN client c ON i.client_id = c.id";
        List<Insurance> result = new ArrayList<>();
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Failed to load all insurance records", e);
            throw new DatabaseException("Failed to load all insurance records", e);
        }
        return result;
    }


    @Override
    public void update(Insurance insurance) {
        delete(insurance.getId());
        save(insurance);
        logger.info("Updated insurance record: {}", insurance.getId());
    }

    @Override
    public void delete(String id) {
        String sql = "DELETE FROM insurance WHERE id = ?";
        try (PreparedStatement ps = dbManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, id);
            int affected = ps.executeUpdate();
            if (affected == 0) {
                logger.warn("Delete did not affect any rows for id: {}", id);
            } else {
                logger.info("Deleted insurance record: {}", id);
            }
        } catch (SQLException e) {
            logger.error("Failed to delete insurance: {}", id, e);
            throw new DatabaseException("Failed to delete insurance record", e);
        }
    }

    private Insurance mapRow(ResultSet rs) throws SQLException {
        String type = rs.getString("insurance_type");
        String id = rs.getString("id");
        String clientId = rs.getString("client_id");
        String clientName = rs.getString("client_name");
        double baseCost = rs.getDouble("base_cost");
        double baseRisk = rs.getDouble("base_risk_level");
        double covAmount = rs.getDouble("coverage_amount");
        double deductible = rs.getDouble("deductible");
        java.time.LocalDate startDate = java.time.LocalDate.parse(rs.getString("start_date"));
        java.time.LocalDate endDate = java.time.LocalDate.parse(rs.getString("end_date"));
        InsuranceStatus status = InsuranceStatus.valueOf(rs.getString("status"));

        String addonsStr = rs.getString("addons");
        List<String> addonsList = new java.util.ArrayList<>();
        if (addonsStr != null && !addonsStr.isEmpty()) {
            addonsList = new java.util.ArrayList<>(java.util.Arrays.asList(addonsStr.split(",")));
        }

        Insurance insurance = switch (type) {
            case "Auto" -> new AutoInsurance(id, clientId, clientName, baseCost, baseRisk, covAmount, deductible,
                    startDate, endDate, status,
                    rs.getDouble("engine_volume"), rs.getInt("driver_experience"),
                    rs.getInt("has_accidents") == 1);
            case "Health" -> new HealthInsurance(id, clientId, clientName, baseCost, baseRisk, covAmount, deductible,
                    startDate, endDate, status,
                    rs.getInt("age"), rs.getInt("chronic_diseases"),
                    rs.getInt("is_smoker") == 1);
            case "Property" -> new PropertyInsurance(id, clientId, clientName, baseCost, baseRisk, covAmount, deductible,
                    startDate, endDate, status,
                    rs.getDouble("property_value"), rs.getInt("build_year"),
                    rs.getInt("has_fire_alarm") == 1);
            case "Travel" -> new TravelInsurance(id, clientId, clientName, baseCost, baseRisk, covAmount, deductible,
                    startDate, endDate, status,
                    rs.getInt("travel_days"), rs.getDouble("country_risk_factor"),
                    rs.getInt("includes_extreme") == 1);
            case "Life" -> new LifeInsurance(id, clientId, clientName, baseCost, baseRisk, covAmount, deductible,
                    startDate, endDate, status,
                    rs.getInt("age_of_insured"),
                    rs.getString("beneficiary_name"));

            default -> throw new DatabaseException("Unknown insurance type in DB: " + type);
        };

        insurance.setAddons(addonsList);

        return insurance;
    }
}

package com.insurance.service;

import com.insurance.dao.DerivativeDao;
import com.insurance.dao.InsuranceDao;
import com.insurance.exception.InsuranceNotFoundException;
import com.insurance.exception.ValidationException;
import com.insurance.model.Derivative;
import com.insurance.model.Insurance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class DerivativeService {

    private static final Logger logger = LoggerFactory.getLogger(DerivativeService.class);

    private final DerivativeDao derivativeDao;
    private final InsuranceDao insuranceDao;

    public DerivativeService(DerivativeDao derivativeDao, InsuranceDao insuranceDao) {
        this.derivativeDao = derivativeDao;
        this.insuranceDao = insuranceDao;
    }

    public Derivative createDerivative(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("name", "Derivative name must not be blank");
        }
        Derivative derivative = new Derivative();
        derivative.setName(name);
        derivativeDao.save(derivative);
        logger.info("Created new derivative: {}", name);
        return derivative;
    }

    public List<Derivative> getAllDerivatives() {
        return derivativeDao.findAll();
    }

    public Derivative getDerivativeById(String id) {
        return derivativeDao.findById(id)
                .orElseThrow(() -> new InsuranceNotFoundException("Derivative not found: " + id));
    }

    public void deleteDerivative(String derivativeId) {
        derivativeDao.delete(derivativeId);
        logger.info("Deleted derivative: {}", derivativeId);
    }

    public Derivative addObligationToDerivative(String derivativeId, String insuranceId) {
        Derivative derivative = getDerivativeById(derivativeId);
        Insurance insurance = insuranceDao.findById(insuranceId)
                .orElseThrow(() -> new InsuranceNotFoundException(insuranceId));

        boolean alreadyLinked = derivative.getObligations().stream()
                .anyMatch(ins -> ins.getId().equals(insuranceId));
        if (alreadyLinked) {
            logger.warn("Insurance {} is already in derivative {}", insuranceId, derivativeId);
            return derivative;
        }

        derivative.addObligation(insurance);
        derivativeDao.addObligation(derivativeId, insuranceId);
        logger.info("Added insurance {} to derivative {}", insuranceId, derivativeId);
        return derivative;
    }

    public Derivative removeObligationFromDerivative(String derivativeId, String insuranceId) {
        Derivative derivative = getDerivativeById(derivativeId);
        derivative.removeObligation(insuranceId);
        derivativeDao.removeObligation(derivativeId, insuranceId);
        logger.info("Removed insurance {} from derivative {}", insuranceId, derivativeId);
        return derivative;
    }

    public double calculateTotalValue(String derivativeId) {
        Derivative derivative = getDerivativeById(derivativeId);
        double total = derivative.calculateTotalValue();
        logger.info("Total value of derivative {}: {}", derivativeId, total);
        return total;
    }

    public Derivative sortObligationsByRisk(String derivativeId) {
        Derivative derivative = getDerivativeById(derivativeId);
        derivative.sortByRiskDescending();
        logger.info("Sorted obligations by risk for derivative: {}", derivativeId);
        return derivative;
    }

    public List<Insurance> findObligationsByCostRange(String derivativeId, double min, double max) {
        if (min > max) {
            throw new ValidationException("costRange", "Min cost must not exceed max cost");
        }
        Derivative derivative = getDerivativeById(derivativeId);
        List<Insurance> found = derivative.findByCostRange(min, max);
        logger.info("Found {} obligations in cost range [{}, {}] for derivative {}",
                found.size(), min, max, derivativeId);
        return found;
    }
}

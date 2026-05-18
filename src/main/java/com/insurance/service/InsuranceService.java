package com.insurance.service;

import com.insurance.dao.InsuranceDao;
import com.insurance.exception.InsuranceNotFoundException;
import com.insurance.exception.ValidationException;
import com.insurance.model.Insurance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;


public class InsuranceService {

    private static final Logger logger = LoggerFactory.getLogger(InsuranceService.class);

    private final InsuranceDao insuranceDao;

    public InsuranceService(InsuranceDao insuranceDao) {
        this.insuranceDao = insuranceDao;
    }


    public void createInsurance(Insurance insurance) {
        validateInsurance(insurance);
        insuranceDao.save(insurance);
        logger.info("Created new {} insurance for client: {}", insurance.getType(), insurance.getClientName());
    }


    public Insurance getInsuranceById(String id) {
        return insuranceDao.findById(id)
                .orElseThrow(() -> {
                    logger.error("Insurance not found: {}", id);
                    return new InsuranceNotFoundException(id);
                });
    }

    public List<Insurance> getAllInsurances() {
        List<Insurance> list = insuranceDao.findAll();
        logger.info("Retrieved {} insurance records", list.size());
        return list;
    }

    public void updateInsurance(Insurance insurance) {
        validateInsurance(insurance);
        insuranceDao.findById(insurance.getId())
                .orElseThrow(() -> new InsuranceNotFoundException(insurance.getId()));
        insuranceDao.update(insurance);
        logger.info("Updated insurance: {}", insurance.getId());
    }

    public void deleteInsurance(String id) {
        insuranceDao.findById(id)
                .orElseThrow(() -> new InsuranceNotFoundException(id));
        insuranceDao.delete(id);
        logger.info("Deleted insurance: {}", id);
    }

    public void validateInsurance(Insurance insurance) {
        if (insurance == null) {
            throw new ValidationException("insurance", "must not be null");
        }
        if (insurance.getClientName() == null || insurance.getClientName().isBlank()) {
            logger.error("Validation failed: client name is blank");
            throw new ValidationException("clientName", "must not be blank");
        }
        if (insurance.getBaseCost() <= 0) {
            logger.error("Validation failed: baseCost is not positive: {}", insurance.getBaseCost());
            throw new ValidationException("baseCost", "must be greater than 0");
        }
        if (insurance.getBaseRiskLevel() < 0 || insurance.getBaseRiskLevel() > 1) {
            logger.error("Validation failed: baseRiskLevel out of range: {}", insurance.getBaseRiskLevel());
            throw new ValidationException("baseRiskLevel", "must be between 0.0 and 1.0");
        }
    }
}

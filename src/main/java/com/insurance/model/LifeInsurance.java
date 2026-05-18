package com.insurance.model;

import java.time.LocalDate;


public class LifeInsurance extends Insurance {

    private int ageOfInsured;

    private String beneficiaryName;

    public LifeInsurance() {
        super();
    }

    public LifeInsurance(String id, String clientId, String clientName, double baseCost, double baseRiskLevel,
                         double coverageAmount, double deductible,
                         LocalDate startDate, LocalDate endDate, InsuranceStatus status,
                         int ageOfInsured, String beneficiaryName) {
        super(id, clientId, clientName, baseCost, baseRiskLevel, coverageAmount, deductible, startDate, endDate, status);
        this.ageOfInsured = ageOfInsured;
        this.beneficiaryName = beneficiaryName;
    }

    @Override
    public double calculateRealRisk() {
        double risk = getBaseRiskLevel();
        if (ageOfInsured > 60) risk += 0.35;
        else if (ageOfInsured > 45) risk += 0.15;

        if (addons.contains("Критичні захворювання")) risk += 0.20;
        if (addons.contains("Виплата при інвалідності")) risk += 0.15;
        if (addons.contains("Подвійна виплата при ДТП")) risk += 0.05;

        return Math.max(0.01, Math.min(1.0, risk));
    }

    @Override
    public double calculateFinalCost() {
        double riskMultiplier = calculateRealRisk() / getBaseRiskLevel();

        double duration = getDurationInYears();

        double cost = (getBaseCost() * riskMultiplier) * duration;

        if (addons.contains("Критичні захворювання")) cost += 220.0 * duration;
        if (addons.contains("Виплата при інвалідності")) cost += 130.0 * duration;
        if (addons.contains("Подвійна виплата при ДТП")) cost += 80.0 * duration;

        cost += coverageAmount * 0.01;

        return cost * (1.0 + Insurance.TAX_RATE + Insurance.BROKER_COMMISSION);
    }

    @Override
    public String getType() {
        return "Life";
    }

    public int getAgeOfInsured() {
        return ageOfInsured;
    }

    public void setAgeOfInsured(int ageOfInsured) {
        this.ageOfInsured = ageOfInsured;
    }

    public String getBeneficiaryName() { return beneficiaryName; }

    public void setBeneficiaryName(String beneficiaryName) { this.beneficiaryName = beneficiaryName; }
}

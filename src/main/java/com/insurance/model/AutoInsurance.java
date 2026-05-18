package com.insurance.model;

import java.time.LocalDate;

public class AutoInsurance extends Insurance {

    private double engineVolume;

    private int driverExperience;

    private boolean hasAccidentsHistory;

    public AutoInsurance() {
        super();
    }

    public AutoInsurance(String id, String clientId, String clientName, double baseCost, double baseRiskLevel,
                         double coverageAmount, double deductible,
                         LocalDate startDate, LocalDate endDate, InsuranceStatus status,
                         double engineVolume, int driverExperience, boolean hasAccidentsHistory) {
        super(id, clientId, clientName, baseCost, baseRiskLevel, coverageAmount, deductible, startDate, endDate, status);
        this.engineVolume = engineVolume;
        this.driverExperience = driverExperience;
        this.hasAccidentsHistory = hasAccidentsHistory;
    }

    @Override
    public double calculateRealRisk() {
        double risk = getBaseRiskLevel();

        if (hasAccidentsHistory) risk += 0.20;
        if (driverExperience < 3) risk += 0.15;
        else if (driverExperience > 10) risk -= 0.05;
        if (engineVolume > 3.0) risk += 0.05;

        if (addons.contains("Підмінне авто")) risk += 0.08;
        if (addons.contains("Безкоштовний евакуатор")) risk += 0.02;

        if (coverageAmount > 0) {
            risk -= (deductible / coverageAmount) * 0.10;
        }

        return Math.max(0.01, Math.min(1.0, risk));
    }

    @Override
    public double calculateFinalCost() {
        double riskMultiplier = calculateRealRisk() / getBaseRiskLevel();

        double duration = getDurationInYears();

        double cost = (getBaseCost() * riskMultiplier) * duration;

        if (addons.contains("Безкоштовний евакуатор")) cost += 40.0 * duration;
        if (addons.contains("Підмінне авто")) cost += 120.0 * duration;

        cost += coverageAmount * 0.005;

        return cost * (1.0 + Insurance.TAX_RATE + Insurance.BROKER_COMMISSION);
    }

    @Override
    public String getType() {
        return "Auto";
    }


    public double getEngineVolume() {
        return engineVolume;
    }

    public void setEngineVolume(double engineVolume) {
        this.engineVolume = engineVolume;
    }

    public int getDriverExperience() {
        return driverExperience;
    }

    public void setDriverExperience(int driverExperience) {
        this.driverExperience = driverExperience;
    }

    public boolean isHasAccidentsHistory() {
        return hasAccidentsHistory;
    }

    public void setHasAccidentsHistory(boolean hasAccidentsHistory) {
        this.hasAccidentsHistory = hasAccidentsHistory;
    }
}

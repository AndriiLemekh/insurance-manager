package com.insurance.model;

import java.time.LocalDate;


public class TravelInsurance extends Insurance {

    private int travelDays;

    private double countryRiskFactor;

    private boolean includesExtremeSports;

    public TravelInsurance() {
        super();
    }

    public TravelInsurance(String id, String clientId, String clientName, double baseCost, double baseRiskLevel,
                           double coverageAmount, double deductible,
                           LocalDate startDate, LocalDate endDate, InsuranceStatus status,
                           int travelDays, double countryRiskFactor, boolean includesExtremeSports) {
        super(id, clientId, clientName, baseCost, baseRiskLevel, coverageAmount, deductible, startDate, endDate, status);
        this.travelDays = travelDays;
        this.countryRiskFactor = countryRiskFactor;
        this.includesExtremeSports = includesExtremeSports;
    }

    @Override
    public double calculateRealRisk() {
        double risk = getBaseRiskLevel() + countryRiskFactor;
        if (includesExtremeSports) risk += 0.25;

        if (addons.contains("Втрата або затримка багажу")) risk += 0.18;

        if (coverageAmount > 0) {
            risk -= (deductible / coverageAmount) * 0.15;
        }
        return Math.max(0.01, Math.min(1.0, risk));
    }

    @Override
    public double calculateFinalCost() {
        double riskMultiplier = calculateRealRisk() / getBaseRiskLevel();

        double cost = (getBaseCost() * travelDays) * riskMultiplier;

        if (addons.contains("Втрата або затримка багажу")) cost += 35.0;

        cost += coverageAmount * 0.002;

        return cost * (1.0 + Insurance.TAX_RATE + Insurance.BROKER_COMMISSION);
    }

    @Override
    public String getType() {
        return "Travel";
    }

    public int getTravelDays() {
        return travelDays;
    }

    public void setTravelDays(int travelDays) {
        this.travelDays = travelDays;
    }

    public double getCountryRiskFactor() {
        return countryRiskFactor;
    }

    public void setCountryRiskFactor(double countryRiskFactor) {
        this.countryRiskFactor = countryRiskFactor;
    }

    public boolean isIncludesExtremeSports() {
        return includesExtremeSports;
    }

    public void setIncludesExtremeSports(boolean includesExtremeSports) {
        this.includesExtremeSports = includesExtremeSports;
    }
}

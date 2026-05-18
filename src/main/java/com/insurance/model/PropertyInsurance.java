package com.insurance.model;

import java.time.LocalDate;

public class PropertyInsurance extends Insurance {

    private double propertyValue;

    private int buildYear;

    private boolean hasFireAlarm;

    public PropertyInsurance() {
        super();
    }

    public PropertyInsurance(String id, String clientId, String clientName, double baseCost, double baseRiskLevel,
                             double coverageAmount, double deductible,
                             LocalDate startDate, LocalDate endDate, InsuranceStatus status,
                             double propertyValue, int buildYear, boolean hasFireAlarm) {
        super(id, clientId, clientName, baseCost, baseRiskLevel, coverageAmount, deductible, startDate, endDate, status);
        this.propertyValue = propertyValue;
        this.buildYear = buildYear;
        this.hasFireAlarm = hasFireAlarm;
    }

    @Override
    public double calculateRealRisk() {
        double risk = getBaseRiskLevel();
        if (hasFireAlarm) risk -= 0.10;

        int buildingAge = java.time.Year.now().getValue() - buildYear;
        if (buildingAge > 40) risk += 0.15;

        if (addons.contains("Захист від затоплення")) risk += 0.05;
        if (addons.contains("Крадіжка зі зломом")) risk += 0.07;
        if (addons.contains("Стихійні лиха")) risk += 0.12;
        if (addons.contains("Відповідальність перед сусідами")) risk += 0.06;

        if (propertyValue > 0) {
            double adequacyRatio = coverageAmount / propertyValue;
            if (adequacyRatio < 0.10) {
                risk += 0.40;
            } else if (adequacyRatio > 0.80) {
                risk -= 0.05;
            }
        }

        if (coverageAmount > 0) {
            risk -= (deductible / coverageAmount) * 0.08;
        }
        return Math.max(0.01, Math.min(1.0, risk));
    }

    @Override
    public double calculateFinalCost() {
        double riskMultiplier = calculateRealRisk() / getBaseRiskLevel();

        double duration = getDurationInYears();

        double cost = (getBaseCost() * riskMultiplier) * duration;

        if (addons.contains("Захист від затоплення")) cost += 45.0 * duration;
        if (addons.contains("Відповідальність перед сусідами")) cost += 55.0 * duration;
        if (addons.contains("Крадіжка зі зломом")) cost += 60.0 * duration;
        if (addons.contains("Стихійні лиха")) cost += 110.0 * duration;

        cost += coverageAmount * 0.003;

        return cost * (1.0 + Insurance.TAX_RATE + Insurance.BROKER_COMMISSION);
    }

    @Override
    public String getType() {
        return "Property";
    }

    public double getPropertyValue() {
        return propertyValue;
    }

    public void setPropertyValue(double propertyValue) {
        this.propertyValue = propertyValue;
    }

    public int getBuildYear() {
        return buildYear;
    }

    public void setBuildYear(int buildYear) {
        this.buildYear = buildYear;
    }

    public boolean isHasFireAlarm() {
        return hasFireAlarm;
    }

    public void setHasFireAlarm(boolean hasFireAlarm) {
        this.hasFireAlarm = hasFireAlarm;
    }
}

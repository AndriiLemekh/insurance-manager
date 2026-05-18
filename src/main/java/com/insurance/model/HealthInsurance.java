package com.insurance.model;

import java.time.LocalDate;

public class HealthInsurance extends Insurance {

    private int age;

    private int chronicDiseasesCount;

    private boolean isSmoker;

    public HealthInsurance() {
        super();
    }

    public HealthInsurance(String id, String clientId, String clientName, double baseCost, double baseRiskLevel,
                           double coverageAmount, double deductible,
                           LocalDate startDate, LocalDate endDate, InsuranceStatus status,
                           int age, int chronicDiseasesCount, boolean isSmoker) {
        super(id, clientId, clientName, baseCost, baseRiskLevel, coverageAmount, deductible, startDate, endDate, status);
        this.age = age;
        this.chronicDiseasesCount = chronicDiseasesCount;
        this.isSmoker = isSmoker;
    }

    @Override
    public double calculateRealRisk() {
        double risk = getBaseRiskLevel();
        if (isSmoker) risk += 0.22;
        if (age > 55) risk += 0.25;
        risk += chronicDiseasesCount * 0.08;

        if (addons.contains("Стоматологія")) risk += 0.30;
        if (addons.contains("Покриття медикаментів")) risk += 0.15;

        if (coverageAmount > 0) {
            risk -= (deductible / coverageAmount) * 0.05;
        }
        return Math.max(0.01, Math.min(1.0, risk));
    }

    @Override
    public double calculateFinalCost() {
        double riskMultiplier = calculateRealRisk() / getBaseRiskLevel();

        double duration = getDurationInYears();

        double cost = (getBaseCost() * riskMultiplier) * duration;

        if (addons.contains("Стоматологія")) cost += 160.0 * duration;
        if (addons.contains("Покриття медикаментів")) cost += 70.0 * duration;

        cost += coverageAmount * 0.012;

        return cost * (1.0 + Insurance.TAX_RATE + Insurance.BROKER_COMMISSION);
    }

    @Override
    public String getType() {
        return "Health";
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getChronicDiseasesCount() {
        return chronicDiseasesCount;
    }

    public void setChronicDiseasesCount(int chronicDiseasesCount) {
        this.chronicDiseasesCount = chronicDiseasesCount;
    }

    public boolean isSmoker() {
        return isSmoker;
    }

    public void setSmoker(boolean smoker) {
        isSmoker = smoker;
    }
}

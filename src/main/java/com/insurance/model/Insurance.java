package com.insurance.model;

import java.util.UUID;

import java.time.LocalDate;

import java.util.List;
import java.util.ArrayList;

public abstract class Insurance {


    public static final double TAX_RATE = 0.03;
    public static final double BROKER_COMMISSION = 0.05;

    private String id;

    protected String clientId;

    private String clientName;

    private double baseCost;

    private double baseRiskLevel;

    private String insuranceType;

    protected double coverageAmount;
    protected double deductible;

    protected LocalDate startDate;
    protected LocalDate endDate;
    protected InsuranceStatus status;

    protected List<String> addons = new ArrayList<>();

    public Insurance() {
        this.id = UUID.randomUUID().toString();
    }


    public Insurance(String id, String clientId, String clientName, double baseCost, double baseRiskLevel,
                     double coverageAmount, double deductible,
                     LocalDate startDate, LocalDate endDate, InsuranceStatus status) {
        this.id = (id == null || id.isBlank()) ? UUID.randomUUID().toString() : id;
        this.clientId = clientId;
        this.clientName = clientName;
        this.baseCost = baseCost;
        this.baseRiskLevel = baseRiskLevel;
        this.coverageAmount = coverageAmount;
        this.deductible = deductible;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public abstract double calculateFinalCost();

    public abstract double calculateRealRisk();

    public abstract String getType();

    protected double getDurationInYears() {
        if (startDate != null && endDate != null) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);

            return Math.max(0.01, days / 365.0);
        }
        return 1.0;
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClientId() { return clientId; }

    public void setClientId(String clientId) { this.clientId = clientId; }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public double getBaseCost() {
        return baseCost;
    }

    public void setBaseCost(double baseCost) {
        this.baseCost = baseCost;
    }

    public double getBaseRiskLevel() {
        return baseRiskLevel;
    }

    public void setBaseRiskLevel(double baseRiskLevel) {
        this.baseRiskLevel = baseRiskLevel;
    }

    public String getInsuranceType() {
        return insuranceType;
    }

    public void setInsuranceType(String insuranceType) {
        this.insuranceType = insuranceType;
    }

    public double getCoverageAmount() { return coverageAmount; }

    public void setCoverageAmount(double coverageAmount) { this.coverageAmount = coverageAmount; }

    public double getDeductible() { return deductible; }

    public void setDeductible(double deductible) { this.deductible = deductible; }

    public LocalDate getStartDate() { return startDate; }

    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }

    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public InsuranceStatus getStatus() { return status; }

    public void setStatus(InsuranceStatus status) { this.status = status; }

    public List<String> getAddons() { return addons; }

    public void setAddons(List<String> addons) { this.addons = addons; }

    @Override
    public String toString() {
        return String.format("[%s] Client: %s | Base Cost: %.2f | Base Risk: %.2f",
                getType(), clientName, baseCost, baseRiskLevel);
    }
}

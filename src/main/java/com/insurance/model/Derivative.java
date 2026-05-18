package com.insurance.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


public class Derivative {

    private String id;

    private String name;

    private List<Insurance> obligations;

    public Derivative() {
        this.id = UUID.randomUUID().toString();
        this.obligations = new ArrayList<>();
    }

    public Derivative(String id, String name) {
        this.id = id;
        this.name = name;
        this.obligations = new ArrayList<>();
    }

    public void addObligation(Insurance insurance) {
        if (insurance == null) {
            throw new IllegalArgumentException("Cannot add null insurance to derivative");
        }
        obligations.add(insurance);
    }

    public boolean removeObligation(String insuranceId) {
        return obligations.removeIf(ins -> ins.getId().equals(insuranceId));
    }

    public double calculateTotalValue() {
        return obligations.stream()
                .mapToDouble(Insurance::calculateFinalCost)
                .sum();
    }

    public void sortByRiskDescending() {
        obligations.sort(Comparator.comparingDouble(Insurance::calculateRealRisk).reversed());
    }

    public List<Insurance> findByCostRange(double min, double max) {
        return obligations.stream()
                .filter(ins -> ins.calculateFinalCost() >= min && ins.calculateFinalCost() <= max)
                .collect(Collectors.toList());
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Insurance> getObligations() {
        return obligations;
    }

    public void setObligations(List<Insurance> obligations) {
        this.obligations = obligations;
    }

    @Override
    public String toString() {
        return String.format("Derivative[%s] name='%s', obligations=%d, totalValue=%.2f",
                id, name, obligations.size(), calculateTotalValue());
    }
}

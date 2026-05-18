package com.insurance.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DerivativeTest {

    private Derivative derivative;
    private AutoInsurance lowRisk;
    private HealthInsurance highRisk;
    private TravelInsurance midRisk;

    @BeforeEach
    void setUp() {
        derivative = new Derivative("d1", "Test Derivative");
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusYears(1);

        lowRisk = new AutoInsurance("a1", "1","Alice", 500.0, 0.1, 10000.0, 500.0, start, end, InsuranceStatus.ACTIVE, 1.0, 10, false);
        highRisk = new HealthInsurance("h1", "2","Bob", 800.0, 0.5, 20000.0, 1000.0, start, end, InsuranceStatus.ACTIVE, 70, 3, true);
        midRisk = new TravelInsurance("t1", "3","Carol", 300.0, 0.3, 5000.0, 0.0, start, end, InsuranceStatus.ACTIVE, 10, 0.5, false);

        derivative.addObligation(lowRisk);
        derivative.addObligation(midRisk);
        derivative.addObligation(highRisk);
    }

    @Test
    @DisplayName("Derivative: calculateTotalValue sums all final costs")
    void derivative_calculateTotalValue() {
        double expected = lowRisk.calculateFinalCost() + midRisk.calculateFinalCost() + highRisk.calculateFinalCost();
        assertEquals(expected, derivative.calculateTotalValue(), 0.01);
    }

    @Test
    @DisplayName("Derivative: sortByRiskDescending puts highest risk first")
    void derivative_sortByRiskDescending() {
        derivative.sortByRiskDescending();
        List<Insurance> sorted = derivative.getObligations();
        double firstRisk = sorted.getFirst().calculateRealRisk();
        double lastRisk = sorted.getLast().calculateRealRisk();
        assertTrue(firstRisk >= lastRisk);
    }

    @Test
    @DisplayName("Derivative: removeObligation returns true when found")
    void derivative_removeByIdSuccess() {
        boolean removed = derivative.removeObligation("a1");
        assertTrue(removed);
        assertEquals(2, derivative.getObligations().size());
    }

    @Test
    @DisplayName("Derivative: empty derivative has total value of 0.0")
    void derivative_emptyTotalValueIsZero() {
        Derivative empty = new Derivative("d2", "Empty");
        assertEquals(0.0, empty.calculateTotalValue(), 0.001);
    }
}
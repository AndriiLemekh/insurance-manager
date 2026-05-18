package com.insurance.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class InsuranceModelTest {

    private final LocalDate start = LocalDate.now();
    private final LocalDate end = LocalDate.now().plusYears(1);


    @Test
    @DisplayName("AutoInsurance: base cost increases with engine volume")
    void autoInsurance_engineVolumeCostIncrease() {
        AutoInsurance smallEngine = new AutoInsurance("id1", "1","Alice", 1000.0, 0.3, 10000.0, 500.0, start, end, InsuranceStatus.ACTIVE, 1.5, 10, false);
        AutoInsurance largeEngine = new AutoInsurance("id2", "2", "Alice", 1000.0, 0.3, 10000.0, 500.0, start, end, InsuranceStatus.ACTIVE, 4.0, 10, false);

        assertTrue(largeEngine.calculateFinalCost() > smallEngine.calculateFinalCost());
    }

    @Test
    @DisplayName("AutoInsurance: inexperienced driver with accidents is most expensive")
    void autoInsurance_highRiskDriver() {
        AutoInsurance safeDriver = new AutoInsurance("id3", "3","Carol", 500.0, 0.2, 10000.0, 500.0, start, end, InsuranceStatus.ACTIVE, 2.0, 15, false);
        AutoInsurance riskyDriver = new AutoInsurance("id4", "4","Dave", 500.0, 0.2, 10000.0, 500.0, start, end, InsuranceStatus.ACTIVE, 2.0, 1, true);

        assertTrue(riskyDriver.calculateRealRisk() > safeDriver.calculateRealRisk());
        assertTrue(riskyDriver.calculateFinalCost() > safeDriver.calculateFinalCost());
    }

    @Test
    @DisplayName("AutoInsurance: type returns 'Auto'")
    void autoInsurance_typeIsAuto() {
        AutoInsurance auto = new AutoInsurance();
        auto.setClientName("Test");
        assertEquals("Auto", auto.getType());
    }


    @Test
    @DisplayName("HealthInsurance: elderly smoker with chronic diseases has high cost")
    void healthInsurance_highRiskClient() {
        HealthInsurance healthy = new HealthInsurance("h1", "1","Frank", 1000.0, 0.1, 10000.0, 500.0, start, end, InsuranceStatus.ACTIVE, 25, 0, false);
        HealthInsurance risky = new HealthInsurance("h2", "2","Eve", 1000.0, 0.1, 10000.0, 500.0, start, end, InsuranceStatus.ACTIVE, 65, 3, true);

        assertTrue(risky.calculateFinalCost() > healthy.calculateFinalCost());
    }

    @Test
    @DisplayName("HealthInsurance: type returns 'Health'")
    void healthInsurance_typeIsHealth() {
        assertEquals("Health", new HealthInsurance().getType());
    }


    @Test
    @DisplayName("PropertyInsurance: fire alarm gives discount and reduces risk")
    void propertyInsurance_fireAlarmDiscount() {
        PropertyInsurance withAlarm = new PropertyInsurance("p1", "1","Jack", 500.0, 0.2, 100000.0, 500.0, start, end, InsuranceStatus.ACTIVE, 200000.0, 2010, true);
        PropertyInsurance withoutAlarm = new PropertyInsurance("p2", "2","Jack", 500.0, 0.2, 100000.0, 500.0, start, end, InsuranceStatus.ACTIVE, 200000.0, 2010, false);

        assertTrue(withAlarm.calculateFinalCost() < withoutAlarm.calculateFinalCost());
        assertTrue(withAlarm.calculateRealRisk() < withoutAlarm.calculateRealRisk());
    }

    @Test
    @DisplayName("PropertyInsurance: type returns 'Property'")
    void propertyInsurance_typeIsProperty() {
        assertEquals("Property", new PropertyInsurance().getType());
    }


    @Test
    @DisplayName("TravelInsurance: extreme sports in risky country is more expensive")
    void travelInsurance_highRiskTravel() {
        TravelInsurance safe = new TravelInsurance("t1", "1","Mary", 500.0, 0.1, 50000.0, 100.0, start, end, InsuranceStatus.ACTIVE, 14, 0.1, false);
        TravelInsurance extreme = new TravelInsurance("t2", "2","Leo", 500.0, 0.1, 50000.0, 100.0, start, end, InsuranceStatus.ACTIVE, 14, 0.9, true);

        assertTrue(extreme.calculateFinalCost() > safe.calculateFinalCost());
    }


    @Test
    @DisplayName("LifeInsurance: age > 60 gives higher cost multiplier")
    void lifeInsurance_elderlyCostMultiplier() {
        LifeInsurance young = new LifeInsurance("l1", "1","Olivia", 1000.0, 0.2, 50000.0, 0.0, start, end, InsuranceStatus.ACTIVE, 25, "Ben");
        LifeInsurance old = new LifeInsurance("l2", "2","Nick", 1000.0, 0.2, 50000.0, 0.0, start, end, InsuranceStatus.ACTIVE, 70, "Ben");

        assertTrue(old.calculateFinalCost() > young.calculateFinalCost());
    }

    @Test
    @DisplayName("Insurance: UUID is auto-generated when no ID provided")
    void insurance_autoGeneratesUUID() {
        AutoInsurance a1 = new AutoInsurance();
        AutoInsurance a2 = new AutoInsurance();
        assertNotNull(a1.getId());
        assertNotEquals(a1.getId(), a2.getId());
    }
}
package com.insurance.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelGetterSetterTest {

    @Test
    @DisplayName("Insurance: All base getters and setters work")
    void testInsuranceBaseGettersSetters() {
        AutoInsurance ins = new AutoInsurance();

        LocalDate start = LocalDate.now();
        LocalDate end = LocalDate.now().plusYears(1);
        List<String> addons = new ArrayList<>();
        addons.add("Addon 1");

        ins.setId("ins-1");
        ins.setClientId("client-1");
        ins.setClientName("John Doe");
        ins.setBaseCost(100.0);
        ins.setBaseRiskLevel(0.1);
        ins.setCoverageAmount(50000.0);
        ins.setDeductible(500.0);
        ins.setStartDate(start);
        ins.setEndDate(end);
        ins.setStatus(InsuranceStatus.EXPIRED);
        ins.setAddons(addons);

        assertEquals("ins-1", ins.getId());
        assertEquals("client-1", ins.getClientId());
        assertEquals("John Doe", ins.getClientName());
        assertEquals(100.0, ins.getBaseCost());
        assertEquals(0.1, ins.getBaseRiskLevel());
        assertEquals(50000.0, ins.getCoverageAmount());
        assertEquals(500.0, ins.getDeductible());
        assertEquals(start, ins.getStartDate());
        assertEquals(end, ins.getEndDate());
        assertEquals(InsuranceStatus.EXPIRED, ins.getStatus());
        assertEquals(1, ins.getAddons().size());
        assertTrue(ins.getAddons().contains("Addon 1"));
    }

    @Test
    @DisplayName("AutoInsurance: Specific getters and setters")
    void testAutoInsuranceGettersSetters() {
        AutoInsurance auto = new AutoInsurance();
        auto.setEngineVolume(2.5);
        auto.setDriverExperience(5);
        auto.setHasAccidentsHistory(true);

        assertEquals(2.5, auto.getEngineVolume());
        assertEquals(5, auto.getDriverExperience());
        assertTrue(auto.isHasAccidentsHistory());
    }

    @Test
    @DisplayName("HealthInsurance: Specific getters and setters")
    void testHealthInsuranceGettersSetters() {
        HealthInsurance health = new HealthInsurance();
        health.setAge(45);
        health.setChronicDiseasesCount(2);
        health.setSmoker(true);

        assertEquals(45, health.getAge());
        assertEquals(2, health.getChronicDiseasesCount());
        assertTrue(health.isSmoker());
    }

    @Test
    @DisplayName("PropertyInsurance: Specific getters and setters")
    void testPropertyInsuranceGettersSetters() {
        PropertyInsurance prop = new PropertyInsurance();
        prop.setPropertyValue(250000.0);
        prop.setBuildYear(1995);
        prop.setHasFireAlarm(true);

        assertEquals(250000.0, prop.getPropertyValue());
        assertEquals(1995, prop.getBuildYear());
        assertTrue(prop.isHasFireAlarm());
    }

    @Test
    @DisplayName("TravelInsurance: Specific getters and setters")
    void testTravelInsuranceGettersSetters() {
        TravelInsurance travel = new TravelInsurance();
        travel.setTravelDays(14);
        travel.setCountryRiskFactor(0.8);
        travel.setIncludesExtremeSports(true);

        assertEquals(14, travel.getTravelDays());
        assertEquals(0.8, travel.getCountryRiskFactor());
        assertTrue(travel.isIncludesExtremeSports());
    }

    @Test
    @DisplayName("LifeInsurance: Specific getters and setters")
    void testLifeInsuranceGettersSetters() {
        LifeInsurance life = new LifeInsurance();
        life.setAgeOfInsured(35);
        life.setBeneficiaryName("Jane Doe");

        assertEquals(35, life.getAgeOfInsured());
        assertEquals("Jane Doe", life.getBeneficiaryName());
    }


    @Test
    @DisplayName("Derivative: Obligations setter and remaining methods")
    void testDerivativeSetters() {
        Derivative derivative = new Derivative();
        List<Insurance> list = new ArrayList<>();
        list.add(new AutoInsurance());

        derivative.setObligations(list);
        assertEquals(1, derivative.getObligations().size());
    }
}
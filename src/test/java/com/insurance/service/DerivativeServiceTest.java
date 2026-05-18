package com.insurance.service;

import com.insurance.dao.DerivativeDao;
import com.insurance.dao.InsuranceDao;
import com.insurance.exception.InsuranceNotFoundException;
import com.insurance.exception.ValidationException;
import com.insurance.model.AutoInsurance;
import com.insurance.model.Derivative;
import com.insurance.model.Insurance;
import com.insurance.model.InsuranceStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DerivativeServiceTest {

    @Mock
    private DerivativeDao derivativeDao;

    @Mock
    private InsuranceDao insuranceDao;

    @InjectMocks
    private DerivativeService derivativeService;

    private Derivative testDerivative;
    private AutoInsurance testInsurance;

    @BeforeEach
    void setUp() {
        testDerivative = new Derivative("d-001", "Test Derivative");
        testInsurance = new AutoInsurance("ins-001", "1","Client A", 1000.0, 0.3, 15000.0, 500.0,
                LocalDate.now(), LocalDate.now().plusYears(1), InsuranceStatus.ACTIVE, 2.0, 5, false);
        testDerivative.addObligation(testInsurance);
    }

    @Test
    @DisplayName("createDerivative: saves and returns derivative with given name")
    void createDerivative_validName_savesDerivative() {
        Derivative result = derivativeService.createDerivative("My Package");
        verify(derivativeDao, times(1)).save(any(Derivative.class));
        assertEquals("My Package", result.getName());
    }

    @Test
    @DisplayName("getDerivativeById: returns derivative when found")
    void getDerivativeById_found_returnsDerivative() {
        when(derivativeDao.findById("d-001")).thenReturn(Optional.of(testDerivative));
        Derivative result = derivativeService.getDerivativeById("d-001");
        assertEquals(testDerivative, result);
    }

    @Test
    @DisplayName("sortObligationsByRisk: returns derivative with sorted obligations")
    void sortObligationsByRisk_returnsSortedDerivative() {
        AutoInsurance lowRisk = new AutoInsurance("ins-low", "1","Low Risk", 200.0, 0.05, 5000.0, 500.0,
                LocalDate.now(), LocalDate.now().plusYears(1), InsuranceStatus.ACTIVE, 1.0, 15, false);
        testDerivative.addObligation(lowRisk);

        when(derivativeDao.findById("d-001")).thenReturn(Optional.of(testDerivative));
        Derivative result = derivativeService.sortObligationsByRisk("d-001");

        List<Insurance> sorted = result.getObligations();
        assertTrue(sorted.get(0).calculateRealRisk() >= sorted.get(1).calculateRealRisk());
    }

    @Test
    @DisplayName("findObligationsByCostRange: returns matching policies")
    void findByCostRange_returnsMatchingPolicies() {
        when(derivativeDao.findById("d-001")).thenReturn(Optional.of(testDerivative));
        double cost = testInsurance.calculateFinalCost();

        List<Insurance> found = derivativeService.findObligationsByCostRange("d-001", cost - 1, cost + 1);
        assertEquals(1, found.size());
    }
}
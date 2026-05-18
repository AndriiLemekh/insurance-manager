package com.insurance.service;

import com.insurance.dao.InsuranceDao;
import com.insurance.exception.InsuranceNotFoundException;
import com.insurance.exception.ValidationException;
import com.insurance.model.AutoInsurance;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InsuranceServiceTest {

    @Mock
    private InsuranceDao insuranceDao;

    @InjectMocks
    private InsuranceService insuranceService;

    private AutoInsurance validInsurance;

    @BeforeEach
    void setUp() {
        validInsurance = new AutoInsurance("id-001", "1","Test Client", 500.0, 0.3, 10000.0, 500.0,
                LocalDate.now(), LocalDate.now().plusYears(1), InsuranceStatus.ACTIVE, 2.0, 5, false);
    }

    @Test
    @DisplayName("createInsurance: calls dao.save() for valid insurance")
    void createInsurance_validData_callsSave() {
        insuranceService.createInsurance(validInsurance);
        verify(insuranceDao, times(1)).save(validInsurance);
    }

    @Test
    @DisplayName("createInsurance: throws ValidationException for zero baseCost")
    void createInsurance_zeroBaseCost_throwsValidation() {
        validInsurance.setBaseCost(0.0);
        assertThrows(ValidationException.class, () -> insuranceService.createInsurance(validInsurance));
        verify(insuranceDao, never()).save(any());
    }

    @Test
    @DisplayName("getInsuranceById: returns insurance when found by DAO")
    void getInsuranceById_found_returnsInsurance() {
        when(insuranceDao.findById("id-001")).thenReturn(Optional.of(validInsurance));
        Insurance result = insuranceService.getInsuranceById("id-001");
        assertEquals(validInsurance, result);
    }

    @Test
    @DisplayName("getAllInsurances: returns list from DAO")
    void getAllInsurances_returnsList() {
        List<Insurance> mockList = Arrays.asList(validInsurance,
                new AutoInsurance("id-002", "1","Other", 200.0, 0.2, 5000.0, 500.0, LocalDate.now(), LocalDate.now().plusYears(1), InsuranceStatus.ACTIVE, 1.6, 3, false));
        when(insuranceDao.findAll()).thenReturn(mockList);

        List<Insurance> result = insuranceService.getAllInsurances();
        assertEquals(2, result.size());
        verify(insuranceDao, times(1)).findAll();
    }

    @Test
    @DisplayName("deleteInsurance: calls dao.delete() when insurance exists")
    void deleteInsurance_exists_callsDelete() {
        when(insuranceDao.findById("id-001")).thenReturn(Optional.of(validInsurance));
        insuranceService.deleteInsurance("id-001");
        verify(insuranceDao, times(1)).delete("id-001");
    }
}
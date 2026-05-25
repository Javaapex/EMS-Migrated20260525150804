package com.employee.system.controller;

import com.employee.system.dto.SalaryDTO;
import com.employee.system.service.SalaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SalaryControllerTest {

    @Mock
    private SalaryService salaryService;

    @InjectMocks
    private SalaryController salaryController;

    private SalaryDTO sampleSalaryDTO;

    @BeforeEach
    void setUp() {
        sampleSalaryDTO = new SalaryDTO();
    }

    // ===================== addSalary Tests =====================

    @Test
    void addSalary_ShouldReturnCreatedStatus_WhenValidSalaryDTO() {
        SalaryDTO inputDTO = new SalaryDTO();
        SalaryDTO createdDTO = new SalaryDTO();
        when(salaryService.addSalary(inputDTO)).thenReturn(createdDTO);

        ResponseEntity<SalaryDTO> response = salaryController.addSalary(inputDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdDTO, response.getBody());
        verify(salaryService, times(1)).addSalary(inputDTO);
    }

    @Test
    void addSalary_ShouldReturnBodyFromService_WhenServiceReturnsDTO() {
        SalaryDTO inputDTO = new SalaryDTO();
        SalaryDTO returnedDTO = new SalaryDTO();
        when(salaryService.addSalary(any(SalaryDTO.class))).thenReturn(returnedDTO);

        ResponseEntity<SalaryDTO> response = salaryController.addSalary(inputDTO);

        assertNotNull(response.getBody());
        assertSame(returnedDTO, response.getBody());
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void addSalary_ShouldPropagateException_WhenServiceThrows() {
        SalaryDTO inputDTO = new SalaryDTO();
        when(salaryService.addSalary(any(SalaryDTO.class))).thenThrow(new RuntimeException("Service error"));

        assertThrows(RuntimeException.class, () -> salaryController.addSalary(inputDTO));
        verify(salaryService, times(1)).addSalary(inputDTO);
    }

    // ===================== getSalaryById Tests =====================

    @Test
    void getSalaryById_ShouldReturnOkStatus_WhenSalaryExists() {
        Long id = 1L;
        SalaryDTO salaryDTO = new SalaryDTO();
        when(salaryService.getSalaryById(id)).thenReturn(salaryDTO);

        ResponseEntity<SalaryDTO> response = salaryController.getSalaryById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(salaryDTO, response.getBody());
        verify(salaryService, times(1)).getSalaryById(id);
    }

    @Test
    void getSalaryById_ShouldReturnCorrectBody_WhenCalledWithValidId() {
        Long id = 42L;
        SalaryDTO expectedDTO = new SalaryDTO();
        when(salaryService.getSalaryById(42L)).thenReturn(expectedDTO);

        ResponseEntity<SalaryDTO> response = salaryController.getSalaryById(id);

        assertSame(expectedDTO, response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void getSalaryById_ShouldPropagateException_WhenServiceThrows() {
        Long id = 999L;
        when(salaryService.getSalaryById(id)).thenThrow(new RuntimeException("Not found"));

        assertThrows(RuntimeException.class, () -> salaryController.getSalaryById(id));
    }

    // ===================== getSalaryByEmployeeAndMonth Tests =====================

    @Test
    void getSalaryByEmployeeAndMonth_ShouldReturnOk_WhenValidParams() {
        Long employeeId = 1L;
        Integer month = 5;
        Integer year = 2024;
        SalaryDTO salaryDTO = new SalaryDTO();
        when(salaryService.getSalaryByEmployeeAndMonth(employeeId, month, year)).thenReturn(salaryDTO);

        ResponseEntity<SalaryDTO> response = salaryController.getSalaryByEmployeeAndMonth(employeeId, month, year);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(salaryDTO, response.getBody());
        verify(salaryService, times(1)).getSalaryByEmployeeAndMonth(employeeId, month, year);
    }

    @Test
    void getSalaryByEmployeeAndMonth_ShouldReturnCorrectDTO_WhenServiceReturnsData() {
        Long employeeId = 10L;
        Integer month = 12;
        Integer year = 2023;
        SalaryDTO expectedDTO = new SalaryDTO();
        when(salaryService.getSalaryByEmployeeAndMonth(10L, 12, 2023)).thenReturn(expectedDTO);

        ResponseEntity<SalaryDTO
package com.employee.system.controller;

import com.employee.system.dto.EmployeeDTO;
import com.employee.system.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    private EmployeeDTO sampleEmployeeDTO;

    @BeforeEach
    void setUp() {
        sampleEmployeeDTO = new EmployeeDTO();
        sampleEmployeeDTO.setId(1L);
        sampleEmployeeDTO.setEmployeeId("EMP001");
        sampleEmployeeDTO.setFirstName("John");
        sampleEmployeeDTO.setLastName("Doe");
        sampleEmployeeDTO.setEmail("john.doe@example.com");
        sampleEmployeeDTO.setDepartment("Engineering");
        sampleEmployeeDTO.setDesignation("Software Engineer");
        sampleEmployeeDTO.setStatus("ACTIVE");
    }

    // ===================== createEmployee Tests =====================

    @Test
    void createEmployee_ShouldReturnCreatedStatus_WhenValidInput() {
        when(employeeService.createEmployee(any(EmployeeDTO.class))).thenReturn(sampleEmployeeDTO);

        ResponseEntity<EmployeeDTO> response = employeeController.createEmployee(sampleEmployeeDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("EMP001", response.getBody().getEmployeeId());
        assertEquals("John", response.getBody().getFirstName());
        verify(employeeService, times(1)).createEmployee(any(EmployeeDTO.class));
    }

    @Test
    void createEmployee_ShouldReturnCreatedEmployee_WithCorrectBody() {
        EmployeeDTO inputDTO = new EmployeeDTO();
        inputDTO.setFirstName("Jane");
        inputDTO.setLastName("Smith");
        inputDTO.setEmail("jane.smith@example.com");

        EmployeeDTO createdDTO = new EmployeeDTO();
        createdDTO.setId(2L);
        createdDTO.setFirstName("Jane");
        createdDTO.setLastName("Smith");
        createdDTO.setEmail("jane.smith@example.com");
        createdDTO.setEmployeeId("EMP002");

        when(employeeService.createEmployee(any(EmployeeDTO.class))).thenReturn(createdDTO);

        ResponseEntity<EmployeeDTO> response = employeeController.createEmployee(inputDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(2L, response.getBody().getId());
        assertEquals("EMP002", response.getBody().getEmployeeId());
        assertEquals("Jane", response.getBody().getFirstName());
    }

    @Test
    void createEmployee_ShouldPropagateException_WhenServiceThrows() {
        when(employeeService.createEmployee(any(EmployeeDTO.class)))
                .thenThrow(new RuntimeException("Employee creation failed"));

        assertThrows(RuntimeException.class, () -> employeeController.createEmployee(sampleEmployeeDTO));
        verify(employeeService, times(1)).createEmployee(any(EmployeeDTO.class));
    }

    // ===================== getEmployeeById Tests =====================

    @Test
    void getEmployeeById_ShouldReturnOkStatus_WhenEmployeeExists() {
        when(employeeService.getEmployeeById(1L)).thenReturn(sampleEmployeeDTO);

        ResponseEntity<EmployeeDTO> response = employeeController.getEmployeeById(1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("EMP001", response.getBody().getEmployeeId());
        verify(employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    void getEmployeeById_ShouldReturnCorrectEmployee_ForGivenId() {
        EmployeeDTO anotherEmployee = new EmployeeDTO();
        anotherEmployee.setId(99L);
        anotherEmployee.setFirstName("Alice");
        anotherEmployee.setEmployeeId("EMP099");

        when(employeeService.getEmployeeById(99L)).thenReturn(anotherEmployee);

        ResponseEntity<EmployeeDTO> response = employeeController.getEmployeeById(99L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(99L, response.getBody().getId());
        assertEquals("Alice", response.getBody().getFirstName());
        assertEquals("EMP099", response.getBody().getEmployeeId());
    }

    @Test
    void getEmployeeById_ShouldPropagateException_WhenEmployeeNotFound() {
        when(employeeService.getEmployeeById(999L))
                .thenThrow(new RuntimeException("Employee not found"));

        assertThrows(RuntimeException.class, () -> employeeController.getEmployeeById(999L));
        verify(employeeService, times(1)).getEmployeeById(999L);
    }
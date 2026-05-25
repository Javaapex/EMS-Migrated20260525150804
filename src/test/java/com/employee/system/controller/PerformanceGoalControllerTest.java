package com.employee.system.controller;

import com.employee.system.dto.PerformanceGoalDTO;
import com.employee.system.service.PerformanceGoalService;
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
public class PerformanceGoalControllerTest {

    @Mock
    private PerformanceGoalService goalService;

    @InjectMocks
    private PerformanceGoalController performanceGoalController;

    private PerformanceGoalDTO sampleGoalDTO;

    @BeforeEach
    void setUp() {
        sampleGoalDTO = new PerformanceGoalDTO();
        sampleGoalDTO.setId(1L);
    }

    @Test
    void createGoal_ShouldReturnCreatedStatus_WhenGoalIsCreated() {
        when(goalService.createGoal(any(PerformanceGoalDTO.class))).thenReturn(sampleGoalDTO);

        ResponseEntity<PerformanceGoalDTO> response = performanceGoalController.createGoal(sampleGoalDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(sampleGoalDTO.getId(), response.getBody().getId());
        verify(goalService, times(1)).createGoal(sampleGoalDTO);
    }

    @Test
    void createGoal_ShouldReturnCreatedGoalInBody_WhenServiceReturnsGoal() {
        PerformanceGoalDTO inputDTO = new PerformanceGoalDTO();
        PerformanceGoalDTO returnedDTO = new PerformanceGoalDTO();
        returnedDTO.setId(99L);

        when(goalService.createGoal(inputDTO)).thenReturn(returnedDTO);

        ResponseEntity<PerformanceGoalDTO> response = performanceGoalController.createGoal(inputDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(99L, response.getBody().getId());
    }

    @Test
    void createGoal_ShouldPropagateException_WhenServiceThrows() {
        when(goalService.createGoal(any(PerformanceGoalDTO.class))).thenThrow(new RuntimeException("Service error"));

        assertThrows(RuntimeException.class, () -> performanceGoalController.createGoal(sampleGoalDTO));
    }

    @Test
    void getGoalById_ShouldReturnOkStatus_WhenGoalExists() {
        when(goalService.getGoalById(1L)).thenReturn(sampleGoalDTO);

        ResponseEntity<PerformanceGoalDTO> response = performanceGoalController.getGoalById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(goalService, times(1)).getGoalById(1L);
    }

    @Test
    void getGoalById_ShouldReturnCorrectGoal_WhenIdIsValid() {
        PerformanceGoalDTO goal = new PerformanceGoalDTO();
        goal.setId(42L);
        when(goalService.getGoalById(42L)).thenReturn(goal);

        ResponseEntity<PerformanceGoalDTO> response = performanceGoalController.getGoalById(42L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(42L, response.getBody().getId());
    }

    @Test
    void getGoalById_ShouldPropagateException_WhenGoalNotFound() {
        when(goalService.getGoalById(999L)).thenThrow(new RuntimeException("Goal not found"));

        assertThrows(RuntimeException.class, () -> performanceGoalController.getGoalById(999L));
    }

    @Test
    void getGoalsByEmployee_ShouldReturnOkStatus_WithListOfGoals() {
        List<PerformanceGoalDTO> goals = Arrays.asList(sampleGoalDTO, new PerformanceGoalDTO());
        when(goalService.getGoalsByEmployee(1L)).thenReturn(goals);

        ResponseEntity<List<PerformanceGoalDTO>> response = performanceGoalController.getGoalsByEmployee(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(goalService, times(1)).getGoalsByEmployee(1L);
    }

    @Test
    void getGoalsByEmployee_ShouldReturnEmptyList_WhenNoGoalsExist() {
        when(goalService.getGoalsByEmployee(2L)).thenReturn(Collections.emptyList());

        ResponseEntity<List<PerformanceGoalDTO>> response = performanceGoalController.getGoalsByEmployee(2L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void getGoalsByEmployee_ShouldPropagateException_WhenServiceThrows() {
        when(goalService.getGoalsByEmployee(anyLong())).thenTh
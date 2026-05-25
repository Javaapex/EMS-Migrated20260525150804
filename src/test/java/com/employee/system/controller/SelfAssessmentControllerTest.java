package com.employee.system.controller;

import com.employee.system.dto.SelfAssessmentDTO;
import com.employee.system.service.SelfAssessmentService;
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
public class SelfAssessmentControllerTest {

    @Mock
    private SelfAssessmentService assessmentService;

    @InjectMocks
    private SelfAssessmentController selfAssessmentController;

    private SelfAssessmentDTO sampleDTO;

    @BeforeEach
    void setUp() {
        sampleDTO = new SelfAssessmentDTO();
    }

    // ---- createAssessment ----

    @Test
    void createAssessment_returnsCreatedStatus() {
        SelfAssessmentDTO input = new SelfAssessmentDTO();
        SelfAssessmentDTO created = new SelfAssessmentDTO();
        when(assessmentService.createAssessment(input)).thenReturn(created);

        ResponseEntity<SelfAssessmentDTO> response = selfAssessmentController.createAssessment(input);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(created, response.getBody());
        verify(assessmentService, times(1)).createAssessment(input);
    }

    @Test
    void createAssessment_returnsBodyFromService() {
        SelfAssessmentDTO input = new SelfAssessmentDTO();
        SelfAssessmentDTO serviceResult = new SelfAssessmentDTO();
        when(assessmentService.createAssessment(any(SelfAssessmentDTO.class))).thenReturn(serviceResult);

        ResponseEntity<SelfAssessmentDTO> response = selfAssessmentController.createAssessment(input);

        assertNotNull(response.getBody());
        assertSame(serviceResult, response.getBody());
    }

    @Test
    void createAssessment_serviceThrowsException_propagates() {
        SelfAssessmentDTO input = new SelfAssessmentDTO();
        when(assessmentService.createAssessment(any())).thenThrow(new RuntimeException("Service error"));

        assertThrows(RuntimeException.class, () -> selfAssessmentController.createAssessment(input));
    }

    // ---- getAssessmentById ----

    @Test
    void getAssessmentById_returnsOkWithBody() {
        SelfAssessmentDTO dto = new SelfAssessmentDTO();
        when(assessmentService.getAssessmentById(1L)).thenReturn(dto);

        ResponseEntity<SelfAssessmentDTO> response = selfAssessmentController.getAssessmentById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(dto, response.getBody());
        verify(assessmentService).getAssessmentById(1L);
    }

    @Test
    void getAssessmentById_differentId_callsServiceWithCorrectId() {
        SelfAssessmentDTO dto = new SelfAssessmentDTO();
        when(assessmentService.getAssessmentById(99L)).thenReturn(dto);

        ResponseEntity<SelfAssessmentDTO> response = selfAssessmentController.getAssessmentById(99L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(assessmentService).getAssessmentById(99L);
        verify(assessmentService, never()).getAssessmentById(1L);
    }

    @Test
    void getAssessmentById_serviceThrowsException_propagates() {
        when(assessmentService.getAssessmentById(anyLong())).thenThrow(new RuntimeException("Not found"));

        assertThrows(RuntimeException.class, () -> selfAssessmentController.getAssessmentById(1L));
    }

    // ---- getAssessmentsByEmployee ----

    @Test
    void getAssessmentsByEmployee_returnsOkWithList() {
        SelfAssessmentDTO dto1 = new SelfAssessmentDTO();
        SelfAssessmentDTO dto2 = new SelfAssessmentDTO();
        List<SelfAssessmentDTO> list = Arrays.asList(dto1, dto2);
        when(assessmentService.getAssessmentsByEmployee(10L)).thenReturn(list);

        ResponseEntity<List<SelfAssessmentDTO>> response = selfAssessmentController.getAssessmentsByEmployee(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(assessmentService).getAssessmentsByEmployee(10L);
    }

    @Test
    void getAssessmentsByEmployee_emptyList_returnsOkWithEmptyBody() {
        when(assessmentService.getAssessmentsByEmployee(anyLong())).thenReturn(Collections.emptyList());

        ResponseEntity<List<SelfAssessmentDTO>> response = selfAssessmentController.getAssessmentsByEmployee(5L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void getAssessmentsByEmployee_serviceThrowsException_propagates() {
        when(assessmentService.getAssessmentsByEmployee(anyLong())).thenThrow(new Runtime
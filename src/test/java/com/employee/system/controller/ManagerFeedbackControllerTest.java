package com.employee.system.controller;

import com.employee.system.dto.ManagerFeedbackDTO;
import com.employee.system.service.ManagerFeedbackService;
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
public class ManagerFeedbackControllerTest {

    @Mock
    private ManagerFeedbackService feedbackService;

    @InjectMocks
    private ManagerFeedbackController managerFeedbackController;

    private ManagerFeedbackDTO sampleFeedbackDTO;

    @BeforeEach
    void setUp() {
        sampleFeedbackDTO = new ManagerFeedbackDTO();
    }

    // ---- provideFeedback ----

    @Test
    void provideFeedback_shouldReturnCreatedStatus_whenFeedbackIsProvided() {
        ManagerFeedbackDTO inputDTO = new ManagerFeedbackDTO();
        ManagerFeedbackDTO createdDTO = new ManagerFeedbackDTO();
        when(feedbackService.provideFeedback(inputDTO)).thenReturn(createdDTO);

        ResponseEntity<ManagerFeedbackDTO> response = managerFeedbackController.provideFeedback(inputDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdDTO, response.getBody());
        verify(feedbackService, times(1)).provideFeedback(inputDTO);
    }

    @Test
    void provideFeedback_shouldReturnBodyFromService_whenServiceReturnsDTO() {
        ManagerFeedbackDTO inputDTO = new ManagerFeedbackDTO();
        ManagerFeedbackDTO returnedDTO = new ManagerFeedbackDTO();
        when(feedbackService.provideFeedback(any(ManagerFeedbackDTO.class))).thenReturn(returnedDTO);

        ResponseEntity<ManagerFeedbackDTO> response = managerFeedbackController.provideFeedback(inputDTO);

        assertNotNull(response.getBody());
        assertSame(returnedDTO, response.getBody());
    }

    @Test
    void provideFeedback_shouldPropagateException_whenServiceThrows() {
        ManagerFeedbackDTO inputDTO = new ManagerFeedbackDTO();
        when(feedbackService.provideFeedback(any())).thenThrow(new RuntimeException("Service error"));

        assertThrows(RuntimeException.class, () -> managerFeedbackController.provideFeedback(inputDTO));
    }

    // ---- getFeedbackById ----

    @Test
    void getFeedbackById_shouldReturnOkStatus_whenFeedbackExists() {
        Long id = 1L;
        ManagerFeedbackDTO dto = new ManagerFeedbackDTO();
        when(feedbackService.getFeedbackById(id)).thenReturn(dto);

        ResponseEntity<ManagerFeedbackDTO> response = managerFeedbackController.getFeedbackById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dto, response.getBody());
        verify(feedbackService, times(1)).getFeedbackById(id);
    }

    @Test
    void getFeedbackById_shouldReturnCorrectBody_whenCalledWithValidId() {
        Long id = 42L;
        ManagerFeedbackDTO dto = new ManagerFeedbackDTO();
        when(feedbackService.getFeedbackById(42L)).thenReturn(dto);

        ResponseEntity<ManagerFeedbackDTO> response = managerFeedbackController.getFeedbackById(id);

        assertSame(dto, response.getBody());
    }

    @Test
    void getFeedbackById_shouldPropagateException_whenServiceThrows() {
        Long id = 99L;
        when(feedbackService.getFeedbackById(id)).thenThrow(new RuntimeException("Not found"));

        assertThrows(RuntimeException.class, () -> managerFeedbackController.getFeedbackById(id));
    }

    // ---- getFeedbackByEmployee ----

    @Test
    void getFeedbackByEmployee_shouldReturnOkStatus_withListOfFeedback() {
        Long employeeId = 10L;
        List<ManagerFeedbackDTO> feedbackList = Arrays.asList(new ManagerFeedbackDTO(), new ManagerFeedbackDTO());
        when(feedbackService.getFeedbackByEmployee(employeeId)).thenReturn(feedbackList);

        ResponseEntity<List<ManagerFeedbackDTO>> response = managerFeedbackController.getFeedbackByEmployee(employeeId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        verify(feedbackService, times(1)).getFeedbackByEmployee(employeeId);
    }

    @Test
    void getFeedbackByEmployee_shouldReturnEmptyList_whenNoFeedbackExists() {
        Long employeeId = 20L;
        when(feedbackService.getFeedbackByEmployee(employeeId)).thenReturn(Collections.emptyList());

        ResponseEntity<List<ManagerFeedbackDTO>> response = managerFeedbackController.getFeedbackByEmployee(employeeId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void getFeedbackByEmployee_shouldPropagateException_whenServiceTh
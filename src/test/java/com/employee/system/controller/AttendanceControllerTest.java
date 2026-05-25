package com.employee.system.controller;

import com.employee.system.dto.AttendanceDTO;
import com.employee.system.service.AttendanceService;
import com.employee.system.service.AttendanceSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AttendanceControllerTest {

    @Mock
    private AttendanceService attendanceService;

    @InjectMocks
    private AttendanceController attendanceController;

    private AttendanceDTO sampleAttendanceDTO;
    private AttendanceSummary sampleSummary;
    private LocalDate sampleDate;
    private LocalDate startDate;
    private LocalDate endDate;

    @BeforeEach
    void setUp() {
        sampleAttendanceDTO = new AttendanceDTO();
        sampleDate = LocalDate.of(2024, 1, 15);
        startDate = LocalDate.of(2024, 1, 1);
        endDate = LocalDate.of(2024, 1, 31);
        sampleSummary = mock(AttendanceSummary.class);
    }

    // ===================== markAttendance Tests =====================

    @Test
    void markAttendance_ShouldReturnCreatedStatus_WhenValidDTOProvided() {
        AttendanceDTO inputDTO = new AttendanceDTO();
        AttendanceDTO createdDTO = new AttendanceDTO();
        when(attendanceService.markAttendance(inputDTO)).thenReturn(createdDTO);

        ResponseEntity<AttendanceDTO> response = attendanceController.markAttendance(inputDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdDTO, response.getBody());
        verify(attendanceService, times(1)).markAttendance(inputDTO);
    }

    @Test
    void markAttendance_ShouldReturnBodyFromService_WhenServiceReturnsDTO() {
        AttendanceDTO inputDTO = new AttendanceDTO();
        AttendanceDTO returnedDTO = new AttendanceDTO();
        when(attendanceService.markAttendance(any(AttendanceDTO.class))).thenReturn(returnedDTO);

        ResponseEntity<AttendanceDTO> response = attendanceController.markAttendance(inputDTO);

        assertNotNull(response.getBody());
        assertSame(returnedDTO, response.getBody());
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void markAttendance_ShouldPropagateException_WhenServiceThrowsException() {
        AttendanceDTO inputDTO = new AttendanceDTO();
        when(attendanceService.markAttendance(inputDTO)).thenThrow(new RuntimeException("Service error"));

        assertThrows(RuntimeException.class, () -> attendanceController.markAttendance(inputDTO));
        verify(attendanceService, times(1)).markAttendance(inputDTO);
    }

    // ===================== getAttendanceById Tests =====================

    @Test
    void getAttendanceById_ShouldReturnOkStatus_WhenIdExists() {
        Long id = 1L;
        AttendanceDTO dto = new AttendanceDTO();
        when(attendanceService.getAttendanceById(id)).thenReturn(dto);

        ResponseEntity<AttendanceDTO> response = attendanceController.getAttendanceById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dto, response.getBody());
        verify(attendanceService, times(1)).getAttendanceById(id);
    }

    @Test
    void getAttendanceById_ShouldReturnCorrectDTO_WhenIdIsValid() {
        Long id = 42L;
        AttendanceDTO expectedDTO = new AttendanceDTO();
        when(attendanceService.getAttendanceById(42L)).thenReturn(expectedDTO);

        ResponseEntity<AttendanceDTO> response = attendanceController.getAttendanceById(id);

        assertSame(expectedDTO, response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void getAttendanceById_ShouldPropagateException_WhenServiceThrowsException() {
        Long id = 999L;
        when(attendanceService.getAttendanceById(id)).thenThrow(new RuntimeException("Not found"));

        assertThrows(RuntimeException.class, () -> attendanceController.getAttendanceById(id));
        verify(attendanceService, times(1)).getAttendanceById(id);
    }

    // ===================== getAttendanceByEmployeeAndDate Tests =====================

    @Test
    void getAttendanceByEmployeeAndDate_ShouldReturnOkStatus_WhenValidParams() {
        Long employeeId = 1L;
        AttendanceDTO dto = new AttendanceDTO();
        when(attendanceService.getAttendanceByEmployeeAndDate(employeeId, sampleDate)).thenReturn(dto);

        ResponseEntity<AttendanceDTO> response = attendanceController.getAttendanceByEmployeeAndDate(employeeId, sampleDate);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dto, response.getBody());
        verify(attendanceService, times(1)).getAttendanceByEmploy
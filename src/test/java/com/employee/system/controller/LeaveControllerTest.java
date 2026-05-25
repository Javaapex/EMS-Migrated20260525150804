package com.employee.system.controller;

import com.employee.system.dto.LeaveBalanceDTO;
import com.employee.system.dto.LeaveDTO;
import com.employee.system.service.LeaveService;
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
public class LeaveControllerTest {

    @Mock
    private LeaveService leaveService;

    @InjectMocks
    private LeaveController leaveController;

    private LeaveDTO sampleLeaveDTO;
    private LeaveBalanceDTO sampleLeaveBalanceDTO;

    @BeforeEach
    void setUp() {
        sampleLeaveDTO = new LeaveDTO();
        sampleLeaveDTO.setId(1L);

        sampleLeaveBalanceDTO = new LeaveBalanceDTO();
    }

    // ===================== applyLeave =====================

    @Test
    void applyLeave_shouldReturnCreatedStatus_whenServiceReturnsLeaveDTO() {
        when(leaveService.applyLeave(any(LeaveDTO.class))).thenReturn(sampleLeaveDTO);

        ResponseEntity<LeaveDTO> response = leaveController.applyLeave(sampleLeaveDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(sampleLeaveDTO, response.getBody());
        verify(leaveService, times(1)).applyLeave(sampleLeaveDTO);
    }

    @Test
    void applyLeave_shouldPassDtoToService_andReturnResult() {
        LeaveDTO inputDto = new LeaveDTO();
        inputDto.setId(99L);
        LeaveDTO returnedDto = new LeaveDTO();
        returnedDto.setId(99L);

        when(leaveService.applyLeave(inputDto)).thenReturn(returnedDto);

        ResponseEntity<LeaveDTO> response = leaveController.applyLeave(inputDto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(99L, response.getBody().getId());
    }

    @Test
    void applyLeave_shouldReturnCreatedStatus_withNullBodyWhenServiceReturnsNull() {
        when(leaveService.applyLeave(any(LeaveDTO.class))).thenReturn(null);

        ResponseEntity<LeaveDTO> response = leaveController.applyLeave(sampleLeaveDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNull(response.getBody());
    }

    // ===================== approveLeave =====================

    @Test
    void approveLeave_shouldReturnOkStatus_whenApproveIsTrue() {
        LeaveDTO approvedDto = new LeaveDTO();
        approvedDto.setId(1L);

        when(leaveService.approveLeave(1L, true)).thenReturn(approvedDto);

        ResponseEntity<LeaveDTO> response = leaveController.approveLeave(1L, true);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(approvedDto, response.getBody());
        verify(leaveService, times(1)).approveLeave(1L, true);
    }

    @Test
    void approveLeave_shouldReturnOkStatus_whenApproveIsFalse() {
        LeaveDTO rejectedDto = new LeaveDTO();
        rejectedDto.setId(2L);

        when(leaveService.approveLeave(2L, false)).thenReturn(rejectedDto);

        ResponseEntity<LeaveDTO> response = leaveController.approveLeave(2L, false);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(rejectedDto, response.getBody());
        verify(leaveService, times(1)).approveLeave(2L, false);
    }

    @Test
    void approveLeave_shouldCallServiceWithCorrectIdAndApproveFlag() {
        when(leaveService.approveLeave(anyLong(), anyBoolean())).thenReturn(sampleLeaveDTO);

        leaveController.approveLeave(10L, true);

        verify(leaveService).approveLeave(10L, true);
    }

    // ===================== getLeavesByEmployee =====================

    @Test
    void getLeavesByEmployee_shouldReturnOkWithListOfLeaves() {
        List<LeaveDTO> leaves = Arrays.asList(sampleLeaveDTO, new LeaveDTO());
        when(leaveService.getLeavesByEmployee(1L)).thenReturn(leaves);

        ResponseEntity<List<LeaveDTO>> response = leaveController.getLeavesByEmployee(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(leaveService, times(1)).getLeavesByEmployee(1L);
    }

    @Test
    void getLeavesByEmployee_shouldReturnEmptyList_whenNoLeavesFound() {
        when(leaveService.getLeavesByEmployee(99L)).thenReturn(Collections.emptyList());

        ResponseEntity<List<LeaveDTO>> response = leaveController.getLeavesByEmployee(99L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
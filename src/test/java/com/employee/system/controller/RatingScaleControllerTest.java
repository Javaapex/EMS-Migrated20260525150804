package com.employee.system.controller;

import com.employee.system.dto.RatingScaleDTO;
import com.employee.system.service.RatingScaleService;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RatingScaleControllerTest {

    @Mock
    private RatingScaleService ratingScaleService;

    @InjectMocks
    private RatingScaleController ratingScaleController;

    private RatingScaleDTO sampleRatingScaleDTO;

    @BeforeEach
    void setUp() {
        sampleRatingScaleDTO = new RatingScaleDTO();
        sampleRatingScaleDTO.setId(1L);
        sampleRatingScaleDTO.setValue(5);
        sampleRatingScaleDTO.setLabel("Excellent");
        sampleRatingScaleDTO.setDescription("Outstanding performance");
        sampleRatingScaleDTO.setActive(true);
    }

    // Tests for getRatingScaleById
    @Test
    void getRatingScaleById_WhenExists_ReturnsOkWithDTO() {
        when(ratingScaleService.getRatingScaleById(1L)).thenReturn(sampleRatingScaleDTO);

        ResponseEntity<RatingScaleDTO> response = ratingScaleController.getRatingScaleById(1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals(5, response.getBody().getValue());
        assertEquals("Excellent", response.getBody().getLabel());
        verify(ratingScaleService, times(1)).getRatingScaleById(1L);
    }

    @Test
    void getRatingScaleById_WhenDifferentId_ReturnsCorrectDTO() {
        RatingScaleDTO anotherDTO = new RatingScaleDTO();
        anotherDTO.setId(99L);
        anotherDTO.setValue(1);
        anotherDTO.setLabel("Poor");
        when(ratingScaleService.getRatingScaleById(99L)).thenReturn(anotherDTO);

        ResponseEntity<RatingScaleDTO> response = ratingScaleController.getRatingScaleById(99L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(99L, response.getBody().getId());
        assertEquals(1, response.getBody().getValue());
        assertEquals("Poor", response.getBody().getLabel());
        verify(ratingScaleService, times(1)).getRatingScaleById(99L);
    }

    @Test
    void getRatingScaleById_WhenServiceThrowsException_PropagatesException() {
        when(ratingScaleService.getRatingScaleById(999L)).thenThrow(new RuntimeException("Rating scale not found"));

        assertThrows(RuntimeException.class, () -> ratingScaleController.getRatingScaleById(999L));
        verify(ratingScaleService, times(1)).getRatingScaleById(999L);
    }

    // Tests for getRatingScaleByValue
    @Test
    void getRatingScaleByValue_WhenExists_ReturnsOkWithDTO() {
        when(ratingScaleService.getRatingScaleByValue(5)).thenReturn(sampleRatingScaleDTO);

        ResponseEntity<RatingScaleDTO> response = ratingScaleController.getRatingScaleByValue(5);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(5, response.getBody().getValue());
        assertEquals("Excellent", response.getBody().getLabel());
        verify(ratingScaleService, times(1)).getRatingScaleByValue(5);
    }

    @Test
    void getRatingScaleByValue_WhenValueIsOne_ReturnsCorrectDTO() {
        RatingScaleDTO poorDTO = new RatingScaleDTO();
        poorDTO.setId(2L);
        poorDTO.setValue(1);
        poorDTO.setLabel("Poor");
        when(ratingScaleService.getRatingScaleByValue(1)).thenReturn(poorDTO);

        ResponseEntity<RatingScaleDTO> response = ratingScaleController.getRatingScaleByValue(1);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getValue());
        assertEquals("Poor", response.getBody().getLabel());
        verify(ratingScaleService, times(1)).getRatingScaleByValue(1);
    }

    @Test
    void getRatingScaleByValue_WhenServiceThrowsException_PropagatesException() {
        when(ratingScaleService.getRatingScaleByValue(0)).thenThrow(new RuntimeException("Value not found"));

        assertThrows(RuntimeException.class, () -> ratingScaleController.getRatingScaleByValue(0));
        verify(ratingScaleService, times(1)).getRatingScaleByValue(0);
    }

    // Tests for getAllActiveRatingScales
    @Test
    void getAllActiveRating
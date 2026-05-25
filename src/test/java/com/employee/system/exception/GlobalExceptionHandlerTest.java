package com.employee.system.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.WebRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @Mock
    private WebRequest webRequest;

    @BeforeEach
    void setUp() {
        when(webRequest.getDescription(false)).thenReturn("uri=/api/test");
    }

    // Tests for handleRuntimeException

    @Test
    void handleRuntimeException_shouldReturnNotFoundStatus() {
        RuntimeException ex = new RuntimeException("Resource not found");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void handleRuntimeException_shouldReturnCorrectErrorResponseBody() {
        RuntimeException ex = new RuntimeException("Employee not found");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response.getBody());
        ErrorResponse body = response.getBody();
        assertEquals(404, body.getStatus());
        assertEquals("Resource Not Found", body.getError());
        assertEquals("Employee not found", body.getMessage());
        assertEquals("/api/test", body.getPath());
        assertNotNull(body.getTimestamp());
    }

    @Test
    void handleRuntimeException_shouldStripUriPrefixFromPath() {
        when(webRequest.getDescription(false)).thenReturn("uri=/employees/123");
        RuntimeException ex = new RuntimeException("Not found");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response.getBody());
        assertEquals("/employees/123", response.getBody().getPath());
    }

    @Test
    void handleRuntimeException_shouldHandleNullMessage() {
        RuntimeException ex = new RuntimeException((String) null);

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response.getBody());
        assertNull(response.getBody().getMessage());
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void handleRuntimeException_shouldSetTimestampToNow() {
        RuntimeException ex = new RuntimeException("Some error");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getTimestamp());
    }

    // Tests for handleIllegalArgumentException

    @Test
    void handleIllegalArgumentException_shouldReturnBadRequestStatus() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid argument");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(ex, webRequest);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleIllegalArgumentException_shouldReturnCorrectErrorResponseBody() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid employee ID");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(ex, webRequest);

        assertNotNull(response.getBody());
        ErrorResponse body = response.getBody();
        assertEquals(400, body.getStatus());
        assertEquals("Bad Request", body.getError());
        assertEquals("Invalid employee ID", body.getMessage());
        assertEquals("/api/test", body.getPath());
        assertNotNull(body.getTimestamp());
    }

    @Test
    void handleIllegalArgumentException_shouldStripUriPrefixFromPath() {
        when(webRequest.getDescription(false)).thenReturn("uri=/employees/invalid");
        IllegalArgumentException ex = new IllegalArgumentException("Bad input");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(ex, webRequest);

        assertNotNull(response.getBody());
        assertEquals("/employees/invalid", response.getBody().getPath());
    }

    @Test
    void handleIllegalArgumentException_shouldHandleNullMessage() {
        IllegalArgumentException ex = new IllegalArgumentException((String) null);

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(ex, webRequest);

        assertNotNull(response.getBody());
        assertNull(response.getBody().getMessage());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleIllegalArgumentException_shouldSetTimestampToNow() {
        IllegalArgumentException ex = new IllegalArgumentException("Some bad argument");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(ex, webRequest);

        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getTimestamp());
    }

    // Tests for handleGlobalException

    @Test
    void handleGlobalException_shouldReturnInternalServerErrorStatus() throws Exception {
        Exception ex = new Exception("Unexpected error");

        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleGlobalException(ex, webRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void handleGlobalException_shouldReturnCorrectErrorResponseBody() throws Exception {
        Exception ex = new Exception("Database connection failed");

        ResponseEntity<ErrorResponse> response
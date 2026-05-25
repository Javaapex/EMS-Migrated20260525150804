package com.employee.system.controller;

import com.employee.system.dto.DocumentDTO;
import com.employee.system.service.DocumentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DocumentControllerTest {

    @Mock
    private DocumentService documentService;

    @InjectMocks
    private DocumentController documentController;

    @Mock
    private MultipartFile multipartFile;

    @Mock
    private Resource resource;

    private DocumentDTO sampleDocumentDTO;

    @BeforeEach
    void setUp() {
        sampleDocumentDTO = new DocumentDTO();
    }

    @Test
    void upload_ShouldReturnCreatedStatus_WhenUploadSucceeds() throws IOException {
        Long employeeId = 1L;
        String docType = "PASSPORT";
        when(documentService.uploadDocument(multipartFile, employeeId, docType)).thenReturn(sampleDocumentDTO);

        ResponseEntity<DocumentDTO> response = documentController.upload(multipartFile, employeeId, docType);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(201, response.getStatusCodeValue());
        assertEquals(sampleDocumentDTO, response.getBody());
        verify(documentService, times(1)).uploadDocument(multipartFile, employeeId, docType);
    }

    @Test
    void upload_ShouldReturnDocumentDTO_WithCorrectBody() throws IOException {
        Long employeeId = 42L;
        String docType = "RESUME";
        DocumentDTO expectedDto = new DocumentDTO();
        when(documentService.uploadDocument(multipartFile, employeeId, docType)).thenReturn(expectedDto);

        ResponseEntity<DocumentDTO> response = documentController.upload(multipartFile, employeeId, docType);

        assertNotNull(response.getBody());
        assertSame(expectedDto, response.getBody());
    }

    @Test
    void upload_ShouldPropagateIOException_WhenServiceThrows() throws IOException {
        Long employeeId = 1L;
        String docType = "ID_CARD";
        when(documentService.uploadDocument(any(), anyLong(), anyString())).thenThrow(new IOException("Upload failed"));

        assertThrows(IOException.class, () -> documentController.upload(multipartFile, employeeId, docType));
        verify(documentService, times(1)).uploadDocument(multipartFile, employeeId, docType);
    }

    @Test
    void upload_ShouldCallServiceWithCorrectParameters() throws IOException {
        Long employeeId = 99L;
        String docType = "CONTRACT";
        when(documentService.uploadDocument(multipartFile, employeeId, docType)).thenReturn(sampleDocumentDTO);

        documentController.upload(multipartFile, employeeId, docType);

        verify(documentService).uploadDocument(eq(multipartFile), eq(employeeId), eq(docType));
    }

    @Test
    void listByEmployee_ShouldReturnOkStatus_WithDocumentList() {
        Long employeeId = 1L;
        List<DocumentDTO> documentList = Arrays.asList(new DocumentDTO(), new DocumentDTO());
        when(documentService.listByEmployee(employeeId)).thenReturn(documentList);

        ResponseEntity<List<DocumentDTO>> response = documentController.listByEmployee(employeeId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(documentService, times(1)).listByEmployee(employeeId);
    }

    @Test
    void listByEmployee_ShouldReturnEmptyList_WhenNoDocuments() {
        Long employeeId = 2L;
        when(documentService.listByEmployee(employeeId)).thenReturn(Collections.emptyList());

        ResponseEntity<List<DocumentDTO>> response = documentController.listByEmployee(employeeId);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void listByEmployee_ShouldReturnCorrectList_ForGivenEmployeeId() {
        Long employeeId = 5L;
        DocumentDTO doc1 = new DocumentDTO();
        DocumentDTO doc2 = new DocumentDTO();
        List<DocumentDTO> expectedList = Arrays.asList(doc1, doc2);
        when(documentService.listByEmployee(employeeId)).thenReturn(expectedList);

        ResponseEntity<List<DocumentDTO>> response = documentController.listByEmployee(employeeId);

        assertEquals(expectedList, response.getBody());
        verify(documentService).listByEmployee(eq(5L));
    }

    @Test
    void listByEmployee_ShouldCallServiceWithCorrectEmployeeId() {
        Long employeeId = 10L;
        when(documentService.listByEmployee(employeeId)).thenReturn(Collections.singletonList(
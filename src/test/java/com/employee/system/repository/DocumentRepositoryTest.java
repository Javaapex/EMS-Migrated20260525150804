package com.employee.system.repository;

import com.employee.system.entity.Document;
import com.employee.system.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class DocumentRepositoryTest {

    private DocumentRepository documentRepository;

    @BeforeEach
    void setUp() throws Exception {
        documentRepository = new DocumentRepository();
        java.lang.reflect.Field docsField = DocumentRepository.class.getDeclaredField("docs");
        docsField.setAccessible(true);
        java.util.Map<?, ?> docs = (java.util.Map<?, ?>) docsField.get(null);
        docs.clear();

        java.lang.reflect.Field nextIdField = DocumentRepository.class.getDeclaredField("nextId");
        nextIdField.setAccessible(true);
        nextIdField.set(null, 1L);
    }

    private Employee createEmployee(Long id) {
        Employee e = new Employee();
        e.setId(id);
        return e;
    }

    private Document createDocument(Employee employee, String docType) {
        Document d = new Document();
        d.setEmployee(employee);
        d.setDocType(docType);
        return d;
    }

    // ---- save() tests ----

    @Test
    void save_newDocument_assignsIdAndDates() {
        Employee emp = createEmployee(1L);
        Document doc = createDocument(emp, "PASSPORT");

        Document saved = documentRepository.save(doc);

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
        assertEquals(LocalDate.now(), saved.getCreatedAt());
        assertEquals(LocalDate.now(), saved.getUpdatedAt());
    }

    @Test
    void save_newDocument_incrementsIdForSubsequentDocuments() {
        Employee emp = createEmployee(1L);
        Document doc1 = createDocument(emp, "PASSPORT");
        Document doc2 = createDocument(emp, "VISA");

        Document saved1 = documentRepository.save(doc1);
        Document saved2 = documentRepository.save(doc2);

        assertEquals(1L, saved1.getId());
        assertEquals(2L, saved2.getId());
    }

    @Test
    void save_existingDocument_doesNotChangeCreatedAtOrId() {
        Employee emp = createEmployee(1L);
        Document doc = createDocument(emp, "PASSPORT");
        Document saved = documentRepository.save(doc);
        Long originalId = saved.getId();
        LocalDate originalCreatedAt = saved.getCreatedAt();

        saved.setDocType("VISA");
        Document updated = documentRepository.save(saved);

        assertEquals(originalId, updated.getId());
        assertEquals(originalCreatedAt, updated.getCreatedAt());
        assertEquals(LocalDate.now(), updated.getUpdatedAt());
        assertEquals("VISA", updated.getDocType());
    }

    @Test
    void save_existingDocument_updatesUpdatedAt() {
        Employee emp = createEmployee(1L);
        Document doc = createDocument(emp, "PASSPORT");
        documentRepository.save(doc);

        doc.setDocType("UPDATED");
        Document updated = documentRepository.save(doc);

        assertEquals(LocalDate.now(), updated.getUpdatedAt());
    }

    @Test
    void save_returnsTheSameDocumentInstance() {
        Employee emp = createEmployee(1L);
        Document doc = createDocument(emp, "PASSPORT");

        Document saved = documentRepository.save(doc);

        assertSame(doc, saved);
    }

    // ---- findById() tests ----

    @Test
    void findById_existingId_returnsDocument() {
        Employee emp = createEmployee(1L);
        Document doc = createDocument(emp, "PASSPORT");
        documentRepository.save(doc);

        Optional<Document> result = documentRepository.findById(doc.getId());

        assertTrue(result.isPresent());
        assertEquals(doc.getId(), result.get().getId());
        assertEquals("PASSPORT", result.get().getDocType());
    }

    @Test
    void findById_nonExistingId_returnsEmpty() {
        Optional<Document> result = documentRepository.findById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void findById_nullId_returnsEmpty() {
        Optional<Document> result = documentRepository.findById(null);

        assertFalse(result.isPresent());
    }

    // ---- findByEmployee() tests ----

    @Test
    void findByEmployee_returnsOnlyDocumentsForThatEmployee() {
        Employee emp1 = createEmployee(1L);
        Employee emp2 = createEmployee(2L);

        Document doc1 = createDocument(emp1, "PASSPORT");
        Document doc2 = createDocument(emp1, "VISA");
        Document doc3 = createDocument(emp2, "PASSPORT");

        documentRepository.save(doc1);
        documentRepository.save(doc2);
        documentRepository.save(doc3);

        List<Document> result = documentRepository.findByEmployee(emp1);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(d -> d.getEmployee().getId().equals(1L)));
    }

    @Test
    void findByEmployee_noDocumentsForEmployee_returnsEmptyList() {
        Employee emp1 = createEmployee(1L);
        Employee emp2 = createEmployee(2L);

        Document doc = createDocument(emp1, "PASSPORT");
        documentRepository.save(doc);

        List<Document> result = documentRepository.findByEmployee(emp2);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void findByEmployee_documentWithNullEmployee_isExcluded() {
        Employee
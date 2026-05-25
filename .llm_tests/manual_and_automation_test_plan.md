# Test Plan: Employee System — Java Migration

---

## 1. Unit Test Inventory

### 1.1 `SystemApplication`

| Method | Assertion |
|---|---|
| `main()` | Application context loads without exceptions (`@SpringBootTest` smoke test) |

```java
@SpringBootTest
class SystemApplicationTests {
    @Test
    void contextLoads() { }
}
```

---

### 1.2 `AttendanceController`

| Method | Class Under Test | What to Assert |
|---|---|---|
| `markAttendance()` | `AttendanceController` | Returns `201 CREATED` + body matches input DTO |
| `markAttendance()` — null body | `AttendanceController` | Returns `400 BAD REQUEST` |
| `getAttendanceById()` — found | `AttendanceController` | Returns `200 OK` + correct DTO |
| `getAttendanceById()` — not found | `AttendanceController` | Returns `404 NOT FOUND` |
| `getAttendanceByEmployeeAndDate()` — valid | `AttendanceController` | Returns `200 OK` + matching record |
| `getAttendanceByEmployeeAndDate()` — no record | `AttendanceController` | Returns `404 NOT FOUND` |

```java
@WebMvcTest(AttendanceController.class)
class AttendanceControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean AttendanceService attendanceService;

    @Test
    void markAttendance_returns201() throws Exception {
        AttendanceDTO dto = new AttendanceDTO(/* ... */);
        when(attendanceService.markAttendance(any())).thenReturn(dto);

        mockMvc.perform(post("/api/attendance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJson(dto)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void getAttendanceById_notFound_returns404() throws Exception {
        when(attendanceService.getAttendanceById(99L))
            .thenThrow(new ResourceNotFoundException("Not found"));

        mockMvc.perform(get("/api/attendance/99"))
               .andExpect(status().isNotFound());
    }
}
```

---

### 1.3 `DocumentController`

| Method | What to Assert |
|---|---|
| `upload()` — valid file | Returns `201`, DTO contains `id`, `fileName`, `docType` |
| `upload()` — missing file param | Returns `400 BAD REQUEST` |
| `upload()` — unsupported media type | Returns `415 UNSUPPORTED MEDIA TYPE` |
| `listByEmployee()` — has docs | Returns `200` + non-empty list |
| `listByEmployee()` — no docs | Returns `200` + empty list `[]` |
| `download()` — valid id | Returns `200`, correct `Content-Disposition` header, non-empty body |
| `download()` — invalid id | Returns `404 NOT FOUND` |

```java
@WebMvcTest(DocumentController.class)
class DocumentControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean DocumentService documentService;

    @Test
    void upload_validFile_returns201() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file", "resume.pdf", "application/pdf", "content".getBytes());
        DocumentDTO dto = new DocumentDTO(1L, "resume.pdf", "RESUME");
        when(documentService.uploadDocument(any(), eq(1L), eq("RESUME"))).thenReturn(dto);

        mockMvc.perform(multipart("/api/documents/upload")
                .file(file)
                .param("employeeId", "1")
                .param("docType", "RESUME"))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.fileName").value("resume.pdf"));
    }
}
```

---

### 1.4 `AttendanceService` (Unit — mocked repository)

| Scenario | Assertion |
|---|---|
| `markAttendance()` — valid DTO | Saved entity returned as DTO; `save()` called once |
| `markAttendance()` — duplicate entry | Throws `DuplicateAttendanceException` or equivalent |
| `getAttendanceById()` — exists | Returns correct mapped DTO |
| `getAttendanceById()` — missing | Throws `ResourceNotFoundException` |
| `getAttendanceSummary()` | Returns `AttendanceSummary` with correct present/absent counts |

---

### 1.5 `DocumentService` (Unit — mocked repository + file system)

| Scenario | Assertion |
|---|---|
| `uploadDocument()` — valid | File stored; DB record created; DTO returned |
| `uploadDocument()` — empty file | Throws `InvalidFileException` |
| `uploadDocument()` — employee not found | Throws `ResourceNotFoundException` |
| `listByEmployee()` | Returns mapped list from repository |
| `downloadDocument()` — valid | Returns `Resource` with correct path |
| `downloadDocument()` — file missing on disk | Throws `MalformedURLException` or `FileNotFoundException` |

---

### 1.6 DTO / Mapper Layer

| Class | Assertion |
|---|---|
| `AttendanceDTO` | All fields serialize/deserialize correctly via Jackson |
| `DocumentDTO` | `fileName`, `docType`, `uploadDate` round-trip without data loss |
| Entity ↔ DTO mapper | No null field leakage; date formats preserved (`ISO-8601`) |

---

## 2. Automated Test Plan

### 2.1 Integration Tests (Spring `@SpringBootTest` + H2 / Testcontainers)

```
src/test/java/com/employee/system/integration/
├── AttendanceIntegrationTest.java
├── DocumentInteg
package com.employee.system.repository;

import com.employee.system.entity.Attendance;
import com.employee.system.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AttendanceRepositoryTest {

    private AttendanceRepository attendanceRepository;

    private Employee emp1;
    private Employee emp2;

    @BeforeEach
    void setUp() {
        // Clear static state via reflection workaround: just create a new instance
        // Since the map is static, we need to clear it before each test
        try {
            java.lang.reflect.Field recordsField = AttendanceRepository.class.getDeclaredField("attendanceRecords");
            recordsField.setAccessible(true);
            java.util.Map<?, ?> map = (java.util.Map<?, ?>) recordsField.get(null);
            map.clear();

            java.lang.reflect.Field nextIdField = AttendanceRepository.class.getDeclaredField("nextId");
            nextIdField.setAccessible(true);
            nextIdField.set(null, 1L);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        attendanceRepository = new AttendanceRepository();

        emp1 = new Employee(1L, "EMP001", "John", "Doe", "john.doe@company.com", "9876543210",
                "IT", "Senior Developer", LocalDate.of(2020, 1, 15),
                "ACTIVE", "123 Main St", LocalDate.of(1990, 5, 20), "MALE",
                LocalDate.now(), LocalDate.now());

        emp2 = new Employee(2L, "EMP002", "Jane", "Smith", "jane.smith@company.com", "9876543211",
                "HR", "HR Manager", LocalDate.of(2019, 3, 10),
                "ACTIVE", "456 Oak Ave", LocalDate.of(1985, 8, 15), "FEMALE",
                LocalDate.now(), LocalDate.now());
    }

    // ===================== save() tests =====================

    @Test
    void save_newAttendance_assignsIdAndDates() {
        Attendance attendance = new Attendance(null, emp2, LocalDate.of(2024, 6, 1), "PRESENT",
                LocalTime.of(9, 0), LocalTime.of(17, 0), "Normal day",
                null, null);

        Attendance saved = attendanceRepository.save(attendance);

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
        assertEquals(LocalDate.now(), saved.getUpdatedAt());
        assertEquals("PRESENT", saved.getStatus());
    }

    @Test
    void save_existingAttendance_updatesUpdatedAtAndDoesNotChangeId() {
        Attendance attendance = new Attendance(null, emp2, LocalDate.of(2024, 6, 1), "PRESENT",
                LocalTime.of(9, 0), LocalTime.of(17, 0), "Normal day",
                null, null);
        Attendance saved = attendanceRepository.save(attendance);
        Long assignedId = saved.getId();

        saved.setStatus("ABSENT");
        Attendance updated = attendanceRepository.save(saved);

        assertEquals(assignedId, updated.getId());
        assertEquals("ABSENT", updated.getStatus());
        assertEquals(LocalDate.now(), updated.getUpdatedAt());
    }

    @Test
    void save_newAttendance_canBeFoundById() {
        Attendance attendance = new Attendance(null, emp2, LocalDate.of(2024, 6, 5), "PRESENT",
                LocalTime.of(8, 30), LocalTime.of(16, 30), "Early shift",
                null, null);

        Attendance saved = attendanceRepository.save(attendance);
        Optional<Attendance> found = attendanceRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals("PRESENT", found.get().getStatus());
    }

    @Test
    void save_multipleNewAttendances_assignsIncrementalIds() {
        Attendance a1 = new Attendance(null, emp2, LocalDate.of(2024, 6, 1), "PRESENT",
                LocalTime.of(9, 0), LocalTime.of(17, 0), "Day 1", null, null);
        Attendance a2 = new Attendance(null, emp2, LocalDate.of(2024, 6, 2), "ABSENT",
                null, null, "Day 2", null, null);

        Attendance saved1 = attendanceRepository.save(a1);
        Attendance saved2 = attendanceRepository.save(a2);

        assertNotEquals(saved1.getId(), saved2.getId());
        assertTrue(saved2.getId() > saved1.getId());
    }

    // ===================== findById() tests =====================

    @Test
    void findById_existingId_returnsAttendance() {
        Optional<Attendance> result = attendanceRepository.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void findById_nonExistingId_returnsEmpty() {
        Optional<Attendance> result = attendanceRepository.findById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void findById_nullId_returnsEmpty() {
        Optional<Attendance> result = attendanceRepository.findById(null);

        assertFalse(result.isPresent());
    }

    // ===================== findByEmployee() tests
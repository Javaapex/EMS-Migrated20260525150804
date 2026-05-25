package com.employee.system.repository;

import com.employee.system.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class EmployeeRepositoryTest {

    private EmployeeRepository employeeRepository;

    @BeforeEach
    void setUp() {
        // Clear static state before each test by using reflection to reset the map
        try {
            java.lang.reflect.Field employeesField = EmployeeRepository.class.getDeclaredField("employees");
            employeesField.setAccessible(true);
            java.util.Map<Long, Employee> map = (java.util.Map<Long, Employee>) employeesField.get(null);
            map.clear();

            java.lang.reflect.Field nextIdField = EmployeeRepository.class.getDeclaredField("nextId");
            nextIdField.setAccessible(true);
            nextIdField.set(null, 1L);
        } catch (Exception e) {
            throw new RuntimeException("Failed to reset static state", e);
        }
        employeeRepository = new EmployeeRepository();
    }

    private Employee createTestEmployee(Long id, String empId, String firstName, String lastName,
                                        String email, String phone, String department,
                                        String designation, String status) {
        return new Employee(
                id, empId, firstName, lastName, email, phone,
                department, designation, LocalDate.of(2022, 1, 1),
                status, "Some Address", LocalDate.of(1990, 1, 1), "MALE",
                LocalDate.now(), LocalDate.now()
        );
    }

    // ===================== save() =====================

    @Test
    void save_newEmployee_assignsIdAndCreatedAt() {
        Employee emp = new Employee(
                null, "EMP999", "Alice", "Wonder", "alice@company.com", "1234567890",
                "IT", "Tester", LocalDate.of(2023, 1, 1),
                "ACTIVE", "100 Test St", LocalDate.of(1993, 4, 10), "FEMALE",
                null, null
        );

        Employee saved = employeeRepository.save(emp);

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
        assertEquals("Alice", saved.getFirstName());
    }

    @Test
    void save_existingEmployee_updatesWithoutChangingId() {
        Optional<Employee> existing = employeeRepository.findById(1L);
        assertTrue(existing.isPresent());

        Employee emp = existing.get();
        emp.setFirstName("UpdatedName");
        Employee saved = employeeRepository.save(emp);

        assertEquals(1L, saved.getId());
        assertEquals("UpdatedName", saved.getFirstName());
        assertNotNull(saved.getUpdatedAt());
    }

    @Test
    void save_newEmployee_incrementsNextId() {
        Employee emp1 = new Employee(
                null, "EMPX1", "Tom", "A", "tom@company.com", "111",
                "IT", "Dev", LocalDate.now(), "ACTIVE", "Addr", LocalDate.of(1990, 1, 1), "MALE", null, null
        );
        Employee emp2 = new Employee(
                null, "EMPX2", "Jerry", "B", "jerry@company.com", "222",
                "IT", "Dev", LocalDate.now(), "ACTIVE", "Addr", LocalDate.of(1991, 1, 1), "MALE", null, null
        );

        Employee saved1 = employeeRepository.save(emp1);
        Employee saved2 = employeeRepository.save(emp2);

        assertNotEquals(saved1.getId(), saved2.getId());
        assertEquals(saved1.getId() + 1, saved2.getId());
    }

    @Test
    void save_returnsPersistedEmployee_canBeFoundById() {
        Employee emp = new Employee(
                null, "EMPABC", "Bob", "Builder", "bob@company.com", "555",
                "Ops", "Manager", LocalDate.now(), "ACTIVE", "Addr", LocalDate.of(1985, 6, 15), "MALE", null, null
        );

        Employee saved = employeeRepository.save(emp);
        Optional<Employee> found = employeeRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Bob", found.get().getFirstName());
        assertEquals("Builder", found.get().getLastName());
    }

    // ===================== findById() =====================

    @Test
    void findById_existingId_returnsEmployee() {
        Optional<Employee> result = employeeRepository.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals("John", result.get().getFirstName());
    }

    @Test
    void findById_nonExistingId_returnsEmpty() {
        Optional<Employee> result = employeeRepository.findById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void findById_nullId_returnsEmpty() {
        Optional<Employee> result = employeeRepository.findById(null);

        assertFalse(result.isPresent());
    }

    // ===================== findByEmployeeId() =====================

    @Test
    void findByEmployeeId_existingEmployeeId_returnsEmployee() {
        Optional<Employee> result = employeeRepository.findByEmployeeId("EMP001");

        assertTrue(result.isPresent());
        assertEquals("EMP001", result.get().getEmployeeId());
        assertEquals("John", result.get().getFirstName());
    }

    @Test
    void findByEmployeeId
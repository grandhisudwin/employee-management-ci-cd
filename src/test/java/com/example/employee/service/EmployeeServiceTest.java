
package com.example.employee.service;

import com.example.employee.model.Employee;
import com.example.employee.repository.EmployeeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployeeServiceTest {

    private EmployeeService employeeService;
    private EmployeeRepository employeeRepository;

    private Map<Integer, Employee> employees;

    @BeforeEach
    void setUp() {

        employeeRepository = mock(EmployeeRepository.class);

        employees = new LinkedHashMap<>();

        employees.put(1, new Employee(
                1, "Rahul", "CSE", 45000,
                "rahul@gmail.com", "9876543210"
        ));

        employees.put(2, new Employee(
                2, "Priya", "ECE", 50000,
                "priya@gmail.com", "9876543211"
        ));

        when(employeeRepository.count()).thenReturn(2L);

        when(employeeRepository.findAll())
                .thenAnswer(invocation ->
                        new ArrayList<>(employees.values()));

        when(employeeRepository.findById(anyInt()))
                .thenAnswer(invocation ->
                        Optional.ofNullable(
                                employees.get(invocation.getArgument(0))
                        ));

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> {
                    Employee employee = invocation.getArgument(0);
                    employees.put(employee.getId(), employee);
                    return employee;
                });

        when(employeeRepository.existsById(anyInt()))
                .thenAnswer(invocation ->
                        employees.containsKey(invocation.getArgument(0)));

        doAnswer(invocation -> {
            employees.remove(invocation.getArgument(0));
            return null;
        }).when(employeeRepository).deleteById(anyInt());

        employeeService = new EmployeeService(employeeRepository);
    }

    @Test
    void testGetAllEmployees() {

        List<Employee> result = employeeService.getAllEmployees();

        assertEquals(2, result.size());
        assertEquals("Rahul", result.get(0).getName());
        assertEquals("Priya", result.get(1).getName());
    }

    @Test
    void testGetEmployeeById() {

        Employee employee = employeeService.getEmployeeById(1);

        assertNotNull(employee);
        assertEquals("Rahul", employee.getName());
        assertEquals("CSE", employee.getDepartment());
    }

    @Test
    void testGetEmployeeByInvalidId() {

        Employee employee = employeeService.getEmployeeById(99);

        assertNull(employee);
    }

    @Test
    void testAddEmployee() {

        Employee newEmployee =
                new Employee(3, "Arjun", "IT", 60000);

        Employee addedEmployee =
                employeeService.addEmployee(newEmployee);

        assertNotNull(addedEmployee);
        assertEquals(3, employeeService.getAllEmployees().size());
        assertEquals("Arjun",
                employeeService.getEmployeeById(3).getName());
    }

    @Test
    void testUpdateEmployee() {

        Employee updatedEmployee =
                new Employee(1, "Rahul Kumar", "IT", 55000);

        Employee result =
                employeeService.updateEmployee(1, updatedEmployee);

        assertNotNull(result);
        assertEquals("Rahul Kumar", result.getName());
        assertEquals("IT", result.getDepartment());
        assertEquals(55000, result.getSalary());
    }

    @Test
    void testUpdateInvalidEmployee() {

        Employee updatedEmployee =
                new Employee(99, "Unknown", "IT", 30000);

        Employee result =
                employeeService.updateEmployee(99, updatedEmployee);

        assertNull(result);
    }

    @Test
    void testDeleteEmployee() {

        boolean deleted = employeeService.deleteEmployee(1);

        assertTrue(deleted);
        assertNull(employeeService.getEmployeeById(1));
        assertEquals(1, employeeService.getAllEmployees().size());
    }

    @Test
    void testDeleteInvalidEmployee() {

        boolean deleted = employeeService.deleteEmployee(99);

        assertFalse(deleted);
        assertEquals(2, employeeService.getAllEmployees().size());
    }
}

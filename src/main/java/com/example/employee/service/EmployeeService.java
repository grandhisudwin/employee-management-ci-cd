
package com.example.employee.service;

import com.example.employee.model.Employee;
import com.example.employee.repository.EmployeeRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    // Connect repository and insert default employees
    public EmployeeService(EmployeeRepository employeeRepository) {

        this.employeeRepository = employeeRepository;

        // Insert default employees only when database is empty
        if (employeeRepository.count() == 0) {

            employeeRepository.save(new Employee(
                    1, "Rahul", "CSE", 45000,
                    "rahul@gmail.com", "9876543210"
            ));

            employeeRepository.save(new Employee(
                    2, "Priya", "ECE", 50000,
                    "priya@gmail.com", "9876543211"
            ));
        }
    }

    // Get all employees
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // Get employee by ID
    public Employee getEmployeeById(int id) {
        return employeeRepository.findById(id).orElse(null);
    }

    // Add employee
    public Employee addEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    // Update all employee details (Admin)
    public Employee updateEmployee(int id, Employee updatedEmployee) {

        Employee existingEmployee = getEmployeeById(id);

        if (existingEmployee == null) {
            return null;
        }

        existingEmployee.setName(updatedEmployee.getName());
        existingEmployee.setDepartment(updatedEmployee.getDepartment());
        existingEmployee.setSalary(updatedEmployee.getSalary());
        existingEmployee.setEmail(updatedEmployee.getEmail());
        existingEmployee.setPhoneNumber(updatedEmployee.getPhoneNumber());

        return employeeRepository.save(existingEmployee);
    }

    // Update only permitted profile details (User)
    public Employee updateEmployeeProfile(
            int id, String name, String email, String phoneNumber) {

        Employee employee = getEmployeeById(id);

        if (employee == null) {
            return null;
        }

        employee.setName(name);
        employee.setEmail(email);
        employee.setPhoneNumber(phoneNumber);

        return employeeRepository.save(employee);
    }

    // Delete employee
    public boolean deleteEmployee(int id) {

        if (!employeeRepository.existsById(id)) {
            return false;
        }

        employeeRepository.deleteById(id);

        return true;
    }
}

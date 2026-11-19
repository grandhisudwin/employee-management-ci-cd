
package com.example.employee.controller;

import com.example.employee.model.AppUser;
import com.example.employee.model.Employee;
import com.example.employee.repository.AppUserRepository;
import com.example.employee.service.EmployeeService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
public class RegistrationController {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeService employeeService;

    public RegistrationController(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            EmployeeService employeeService) {

        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.employeeService = employeeService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegistrationRequest request) {

        // Validate required fields
        if (request.username == null || request.username.isBlank()
                || request.password == null || request.password.isBlank()
                || request.name == null || request.name.isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Please fill all required fields");
        }

        // Check whether username already exists
        if (appUserRepository.existsById(request.username)) {
            return ResponseEntity.badRequest()
                    .body("Username already exists");
        }

        // Generate employee ID
        int newId = employeeService.getAllEmployees()
                .stream()
                .mapToInt(Employee::getId)
                .max()
                .orElse(0) + 1;

        // Create employee profile
        Employee employee = new Employee(
                newId,
                request.name,
                "Not Assigned",
                0,
                request.email,
                request.phoneNumber
        );

        employeeService.addEmployee(employee);

        // Create database user with encrypted password
        AppUser newUser = new AppUser(
                request.username,
                passwordEncoder.encode(request.password),
                "USER",
                newId
        );

        appUserRepository.save(newUser);

        return ResponseEntity.ok(
                "Registration successful! Please login."
        );
    }

    public static class RegistrationRequest {
        public String username;
        public String password;
        public String name;
        public String email;
        public String phoneNumber;
    }
}

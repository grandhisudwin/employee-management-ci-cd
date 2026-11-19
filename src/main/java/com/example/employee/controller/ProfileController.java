
package com.example.employee.controller;

import com.example.employee.model.AppUser;
import com.example.employee.model.Employee;
import com.example.employee.repository.AppUserRepository;
import com.example.employee.service.EmployeeService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/my-profile")
@PreAuthorize("hasRole('USER')")
public class ProfileController {

    private final EmployeeService employeeService;
    private final AppUserRepository appUserRepository;

    public ProfileController(
            EmployeeService employeeService,
            AppUserRepository appUserRepository) {

        this.employeeService = employeeService;
        this.appUserRepository = appUserRepository;
    }

    // View logged-in User profile
    @GetMapping
    public ResponseEntity<Employee> getMyProfile(
            @AuthenticationPrincipal UserDetails user) {

        AppUser appUser = appUserRepository
                .findById(user.getUsername())
                .orElse(null);

        if (appUser == null || appUser.getEmployeeId() == null) {
            return ResponseEntity.notFound().build();
        }

        Employee employee = employeeService.getEmployeeById(
                appUser.getEmployeeId()
        );

        if (employee == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(employee);
    }

    // Update only permitted User profile details
    @PutMapping
    public ResponseEntity<Employee> updateMyProfile(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody Employee updatedEmployee) {

        AppUser appUser = appUserRepository
                .findById(user.getUsername())
                .orElse(null);

        if (appUser == null || appUser.getEmployeeId() == null) {
            return ResponseEntity.notFound().build();
        }

        if (updatedEmployee.getName() == null
                || updatedEmployee.getName().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Employee updated = employeeService.updateEmployeeProfile(
                appUser.getEmployeeId(),
                updatedEmployee.getName(),
                updatedEmployee.getEmail(),
                updatedEmployee.getPhoneNumber()
        );

        if (updated == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updated);
    }
}

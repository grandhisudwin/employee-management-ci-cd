
package com.example.employee.controller;

import com.example.employee.model.AdminProfile;
import com.example.employee.service.AdminProfileService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin-profile")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProfileController {

    private final AdminProfileService adminProfileService;

    public AdminProfileController(
            AdminProfileService adminProfileService) {
        this.adminProfileService = adminProfileService;
    }

    // View Admin profile
    @GetMapping
    public ResponseEntity<AdminProfile> getAdminProfile() {

        return ResponseEntity.ok(
                adminProfileService.getAdminProfile()
        );
    }

    // Update Admin profile
    @PutMapping
    public ResponseEntity<AdminProfile> updateAdminProfile(
            @RequestBody AdminProfile updatedProfile) {

        if (updatedProfile.getName() == null
                || updatedProfile.getName().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                adminProfileService.updateAdminProfile(updatedProfile)
        );
    }
}

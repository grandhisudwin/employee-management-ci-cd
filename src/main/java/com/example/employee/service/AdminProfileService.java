
package com.example.employee.service;

import com.example.employee.model.AdminProfile;
import com.example.employee.repository.AdminProfileRepository;
import org.springframework.stereotype.Service;

@Service
public class AdminProfileService {

    private final AdminProfileRepository adminProfileRepository;

    public AdminProfileService(
            AdminProfileRepository adminProfileRepository) {
        this.adminProfileRepository = adminProfileRepository;
    }

    public AdminProfile getAdminProfile() {
        return adminProfileRepository.findById("admin")
                .orElse(null);
    }

    public AdminProfile updateAdminProfile(
            AdminProfile updatedProfile) {

        AdminProfile existingProfile = getAdminProfile();

        if (existingProfile == null) {
            existingProfile = new AdminProfile(
                    "admin",
                    updatedProfile.getName(),
                    updatedProfile.getEmail(),
                    updatedProfile.getPhoneNumber()
            );
        } else {
            existingProfile.setName(updatedProfile.getName());
            existingProfile.setEmail(updatedProfile.getEmail());
            existingProfile.setPhoneNumber(
                    updatedProfile.getPhoneNumber()
            );
        }

        return adminProfileRepository.save(existingProfile);
    }
}


package com.example.employee.repository;

import com.example.employee.model.AdminProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminProfileRepository
        extends JpaRepository<AdminProfile, String> {

}

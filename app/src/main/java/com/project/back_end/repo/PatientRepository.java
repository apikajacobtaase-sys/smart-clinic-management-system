package com.project.back_end.repo;

import com.project.back_end.models.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Retrieves patient by email using a derived query (2 points)
    Optional<Patient> findByEmail(String email);

    // Retrieves patient using either email or phone number (2 points)
    Optional<Patient> findByEmailOrPhone(String email, String phone);
}

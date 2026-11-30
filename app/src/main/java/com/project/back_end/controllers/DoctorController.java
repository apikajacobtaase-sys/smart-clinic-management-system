package com.project.back_end.controllers;

import com.project.back_end.models.Doctor;
import com.project.back_end.services.DoctorService;
import com.project.back_end.services.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
@CrossOrigin(origins = "*")
public class DoctorController {

    private final DoctorService doctorService;
    private final TokenService tokenService;

    @Autowired
    public DoctorController(DoctorService doctorService, TokenService tokenService) {
        this.doctorService = doctorService;
        this.tokenService = tokenService;
    }

    // GET all doctors (Used in Question 24)
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllDoctors() {
        List<Doctor> doctors = doctorService.getAllDoctors();
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("doctors", doctors);
        return ResponseEntity.ok(response);
    }

    // GET doctor availability using dynamic parameters + token validation (Question 5)
    @GetMapping("/availability/{userRole}/{doctorId}/{date}/{token}")
    public ResponseEntity<Map<String, Object>> getDoctorAvailability(
            @PathVariable String userRole,
            @PathVariable Long doctorId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @PathVariable String token) {

        Map<String, Object> response = new HashMap<>();

        if (!tokenService.validateToken(token)) {
            response.put("status", "error");
            response.put("message", "Invalid or expired authentication token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        List<String> availableSlots = doctorService.getDoctorAvailability(doctorId, date);
        response.put("status", "success");
        response.put("role", userRole);
        response.put("doctorId", doctorId);
        response.put("date", date.toString());
        response.put("availableTimes", availableSlots);
        return ResponseEntity.ok(response);
    }

    // GET doctor details filtered by specialty and time (Used in Question 26)
    @GetMapping("/filter")
    public ResponseEntity<Map<String, Object>> getDoctorsBySpecialtyAndTime(
            @RequestParam String specialty,
            @RequestParam String time) {

        List<Doctor> matchingDoctors = doctorService.findDoctorsBySpecialtyAndTime(specialty, time);
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("specialty", specialty);
        response.put("time", time);
        response.put("doctors", matchingDoctors);
        return ResponseEntity.ok(response);
    }

    // GET doctors by name (Used in Patient Portal search screenshot - Question 17)
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchDoctorsByName(@RequestParam String name) {
        List<Doctor> doctors = doctorService.searchDoctorsByName(name);
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("doctors", doctors);
        return ResponseEntity.ok(response);
    }

    // POST add a new doctor (Admin action - Question 16)
    @PostMapping("/{token}")
    public ResponseEntity<Map<String, Object>> addDoctor(
            @PathVariable String token,
            @Valid @RequestBody Doctor doctor) {

        Map<String, Object> response = new HashMap<>();

        if (!tokenService.validateToken(token)) {
            response.put("status", "error");
            response.put("message", "Unauthorized: Invalid token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Doctor savedDoctor = doctorService.saveDoctor(doctor);
        response.put("status", "success");
        response.put("message", "Doctor added successfully");
        response.put("doctor", savedDoctor);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // POST doctor login
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginDoctor(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");
        return doctorService.validateDoctorLogin(email, password);
    }
}

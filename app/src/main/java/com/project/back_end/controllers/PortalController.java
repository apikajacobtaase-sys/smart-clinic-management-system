package com.project.back_end.controllers;

import com.project.back_end.models.Appointment;
import com.project.back_end.models.Patient;
import com.project.back_end.repo.PatientRepository;
import com.project.back_end.services.AppointmentService;
import com.project.back_end.services.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PortalController {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping("/admin/login")
    public ResponseEntity<Map<String, Object>> adminLogin(@RequestBody Map<String, String> creds) {
        Map<String, Object> res = new HashMap<>();
        if ("admin@smartclinic.com".equals(creds.get("email")) && "admin123".equals(creds.get("password"))) {
            res.put("status", "success");
            res.put("token", tokenService.generateToken("admin@smartclinic.com"));
            return ResponseEntity.ok(res);
        }
        res.put("status", "error");
        res.put("message", "Invalid admin credentials");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(res);
    }

    @PostMapping("/patients/login")
    public ResponseEntity<Map<String, Object>> patientLogin(@RequestBody Map<String, String> creds) {
        Map<String, Object> res = new HashMap<>();
        Optional<Patient> patientOpt = patientRepository.findByEmail(creds.get("email"));
        if (patientOpt.isPresent() && patientOpt.get().getPassword().equals(creds.get("password"))) {
            Patient p = patientOpt.get();
            res.put("status", "success");
            res.put("token", tokenService.generateToken(p.getEmail()));
            res.put("patient", p);
            return ResponseEntity.ok(res);
        }
        res.put("status", "error");
        res.put("message", "Invalid patient credentials");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(res);
    }

    @GetMapping("/appointments/patient/{patientId}/{token}")
    public ResponseEntity<Map<String, Object>> getPatientAppointments(
            @PathVariable Long patientId,
            @PathVariable String token) {
        Map<String, Object> res = new HashMap<>();
        if (!tokenService.validateToken(token)) {
            res.put("status", "error");
            res.put("message", "Invalid token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(res);
        }
        List<Appointment> list = appointmentService.getAppointmentsByPatientId(patientId);
        res.put("status", "success");
        res.put("appointments", list);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/appointments/doctor/{doctorId}/{date}/{token}")
    public ResponseEntity<Map<String, Object>> getDoctorAppointments(
            @PathVariable Long doctorId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @PathVariable String token) {
        Map<String, Object> res = new HashMap<>();
        if (!tokenService.validateToken(token)) {
            res.put("status", "error");
            res.put("message", "Invalid token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(res);
        }
        List<Appointment> list = appointmentService.getAppointmentsForDoctorByDate(doctorId, date);
        res.put("status", "success");
        res.put("appointments", list);
        return ResponseEntity.ok(res);
    }
}

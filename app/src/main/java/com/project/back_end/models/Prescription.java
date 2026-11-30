package com.project.back_end.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "prescription")
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Appointment ID is required")
    @Column(name = "appointment_id", nullable = false)
    private Long appointmentId;

    @NotNull(message = "Patient name is required")
    @Size(min = 3, max = 100, message = "Patient name must be between 3 and 100 characters")
    @Column(name = "patient_name", nullable = false, length = 100)
    private String patientName;

    @NotNull(message = "Medication is required")
    @Size(min = 2, max = 255, message = "Medication must be between 2 and 255 characters")
    @Column(nullable = false, length = 255)
    private String medication;

    @NotNull(message = "Dosage is required")
    @Size(min = 2, max = 100, message = "Dosage must be between 2 and 100 characters")
    @Column(nullable = false, length = 100)
    private String dosage;

    @Column(name = "doctor_notes", columnDefinition = "TEXT")
    private String doctorNotes;

    public Prescription() {
    }

    public Prescription(Long appointmentId, String patientName, String medication, String dosage, String doctorNotes) {
        this.appointmentId = appointmentId;
        this.patientName = patientName;
        this.medication = medication;
        this.dosage = dosage;
        this.doctorNotes = doctorNotes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getMedication() {
        return medication;
    }

    public void setMedication(String medication) {
        this.medication = medication;
    }

    public String getDosage() {
        return dosage;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }
}

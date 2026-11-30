# Smart Clinic Management System — MySQL Database Schema Design

## Overview
The relational database (`smart_clinic`) stores core clinic entities, appointment schedules, doctor availability slots, and prescriptions using normalized tables with primary and foreign key constraints.

---

## Tables & Columns

### 1. `admin`
Stores administrator credentials for managing doctors and viewing system reports.

| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Unique administrator ID |
| `username` | `VARCHAR(100)` | `NOT NULL, UNIQUE` | Admin login username |
| `email` | `VARCHAR(150)` | `NOT NULL, UNIQUE` | Admin email address |
| `password` | `VARCHAR(255)` | `NOT NULL` | Password for authentication |

---

### 2. `doctor`
Stores physician profiles, specialties, and login credentials.

| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Unique doctor ID |
| `name` | `VARCHAR(100)` | `NOT NULL` | Full name of the doctor |
| `specialty` | `VARCHAR(100)` | `NOT NULL` | Medical specialty (e.g., Cardiology) |
| `email` | `VARCHAR(150)` | `NOT NULL, UNIQUE` | Doctor email address |
| `phone` | `VARCHAR(20)` | `NOT NULL` | Contact phone number |
| `password` | `VARCHAR(255)` | `NOT NULL` | Account password |

---

### 3. `doctor_available_times`
Stores the recurring or scheduled available time slots associated with each doctor (`@ElementCollection` mapping in JPA).

| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `doctor_id` | `BIGINT` | `NOT NULL, FOREIGN KEY REFERENCES doctor(id)` | Associated doctor ID |
| `available_times` | `VARCHAR(50)` | `NOT NULL` | Available time slot (e.g., `09:00`, `10:00`) |

---

### 4. `patient`
Stores registered patient information and login credentials.

| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Unique patient ID |
| `name` | `VARCHAR(100)` | `NOT NULL` | Full name of the patient |
| `email` | `VARCHAR(150)` | `NOT NULL, UNIQUE` | Patient email address |
| `phone` | `VARCHAR(20)` | `NOT NULL, UNIQUE` | Patient phone number |
| `password` | `VARCHAR(255)` | `NOT NULL` | Account password |

---

### 5. `appointment`
Links patients and doctors for scheduled consultations.

| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Unique appointment ID |
| `doctor_id` | `BIGINT` | `NOT NULL, FOREIGN KEY REFERENCES doctor(id)` | Assigned doctor |
| `patient_id` | `BIGINT` | `NOT NULL, FOREIGN KEY REFERENCES patient(id)` | Booking patient |
| `appointment_time` | `DATETIME` | `NOT NULL` | Date and time of the appointment |
| `status` | `VARCHAR(50)` | `NOT NULL, DEFAULT 'SCHEDULED'` | Status (`SCHEDULED`, `COMPLETED`, `CANCELLED`) |

---

### 6. `prescription`
Stores medications and dosage instructions issued by doctors for appointments.

| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | Unique prescription ID |
| `appointment_id` | `BIGINT` | `NOT NULL, FOREIGN KEY REFERENCES appointment(id)` | Related appointment |
| `patient_name` | `VARCHAR(100)` | `NOT NULL` | Name of the patient |
| `medication` | `VARCHAR(255)` | `NOT NULL` | Prescribed medication(s) |
| `dosage` | `VARCHAR(100)` | `NOT NULL` | Dosage and frequency instructions |
| `doctor_notes` | `TEXT` | `NULL` | Additional clinical notes |

---

## Entity Relationships
* **Doctor to Appointment (`1:N`):** One doctor can have many appointments (`appointment.doctor_id` → `doctor.id`).
* **Patient to Appointment (`1:N`):** One patient can book many appointments (`appointment.patient_id` → `patient.id`).
* **Doctor to Doctor Available Times (`1:N`):** One doctor has multiple available time slots (`doctor_available_times.doctor_id` → `doctor.id`).
* **Appointment to Prescription (`1:N`):** An appointment can have associated prescriptions (`prescription.appointment_id` → `appointment.id`).

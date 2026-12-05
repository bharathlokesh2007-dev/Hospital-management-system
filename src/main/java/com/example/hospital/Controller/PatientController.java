package com.example.hospital.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.hospital.Model.PatientEntity;
import com.example.hospital.Service.PatientService;

import jakarta.validation.Valid;

/**
 * REST controller exposing CRUD and search endpoints for hospital patients.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PatientController {

    private final PatientService service;

    public PatientController(PatientService service) {
        this.service = service;
    }

    @PostMapping("/patients")
    public ResponseEntity<PatientEntity> createPatient(@Valid @RequestBody PatientEntity patient) {
        PatientEntity saved = service.createPatient(patient);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/patients")
    public List<PatientEntity> getAllPatients() {
        return service.getAllPatients();
    }

    @GetMapping("/patients/{id}")
    public PatientEntity getPatientById(@PathVariable Long id) {
        return service.getPatientById(id);
    }

    @PutMapping("/patients/{id}")
    public PatientEntity updatePatient(@PathVariable Long id, @Valid @RequestBody PatientEntity patient) {
        return service.updatePatient(id, patient);
    }

    @DeleteMapping("/patients/{id}")
    public ResponseEntity<String> deletePatient(@PathVariable Long id) {
        service.deletePatient(id);
        return ResponseEntity.ok("Patient deleted successfully");
    }

    @GetMapping("/patients/disease/{disease}")
    public List<PatientEntity> getPatientsByDisease(@PathVariable String disease) {
        return service.getPatientsByDisease(disease);
    }

    @GetMapping("/patients/gender/{gender}")
    public List<PatientEntity> getPatientsByGender(@PathVariable String gender) {
        return service.getPatientsByGender(gender);
    }
}

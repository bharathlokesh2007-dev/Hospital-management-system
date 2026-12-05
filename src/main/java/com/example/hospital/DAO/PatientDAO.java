package com.example.hospital.DAO;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.example.hospital.Model.PatientEntity;
import com.example.hospital.Repository.PatientRepository;

/**
 * Data access object encapsulating persistence operations for patients.
 */
@Component
public class PatientDAO {

    private final PatientRepository repository;

    public PatientDAO(PatientRepository repository) {
        this.repository = repository;
    }

    public PatientEntity savePatient(PatientEntity patient) {
        return repository.save(patient);
    }

    public List<PatientEntity> getAllPatients() {
        return repository.findAll();
    }

    public PatientEntity getPatientById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Patient not found with ID: " + id));
    }

    public PatientEntity updatePatient(Long id, PatientEntity patient) {
        PatientEntity existing = getPatientById(id);
        existing.setPatientName(patient.getPatientName());
        existing.setAge(patient.getAge());
        existing.setGender(patient.getGender());
        existing.setPhone(patient.getPhone());
        existing.setDisease(patient.getDisease());
        existing.setAdmissionDate(patient.getAdmissionDate());
        return repository.save(existing);
    }

    public void deletePatient(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Patient not found with ID: " + id);
        }
        repository.deleteById(id);
    }

    public List<PatientEntity> findByDisease(String disease) {
        return repository.findByDisease(disease);
    }

    public List<PatientEntity> findByGender(String gender) {
        return repository.findByGender(gender);
    }
}

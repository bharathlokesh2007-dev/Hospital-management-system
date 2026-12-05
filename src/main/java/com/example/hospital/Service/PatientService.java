package com.example.hospital.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.hospital.DAO.PatientDAO;
import com.example.hospital.Model.PatientEntity;

/**
 * Business service layer for hospital patient management.
 */
@Service
public class PatientService {

    private final PatientDAO dao;

    public PatientService(PatientDAO dao) {
        this.dao = dao;
    }

    public PatientEntity createPatient(PatientEntity patient) {
        return dao.savePatient(patient);
    }

    public List<PatientEntity> getAllPatients() {
        return dao.getAllPatients();
    }

    public PatientEntity getPatientById(Long id) {
        return dao.getPatientById(id);
    }

    public PatientEntity updatePatient(Long id, PatientEntity patient) {
        return dao.updatePatient(id, patient);
    }

    public void deletePatient(Long id) {
        dao.deletePatient(id);
    }

    public List<PatientEntity> getPatientsByDisease(String disease) {
        return dao.findByDisease(disease);
    }

    public List<PatientEntity> getPatientsByGender(String gender) {
        return dao.findByGender(gender);
    }
}

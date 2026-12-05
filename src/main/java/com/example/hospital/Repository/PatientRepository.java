package com.example.hospital.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.hospital.Model.PatientEntity;

/**
 * Spring Data JPA repository for patient records.
 */
public interface PatientRepository extends JpaRepository<PatientEntity, Long> {

    @Query("select p from PatientEntity p where lower(p.disease) like lower(concat('%', :disease, '%'))")
    List<PatientEntity> findByDisease(@Param("disease") String disease);

    @Query("select p from PatientEntity p where lower(p.gender) = lower(:gender)")
    List<PatientEntity> findByGender(@Param("gender") String gender);
}

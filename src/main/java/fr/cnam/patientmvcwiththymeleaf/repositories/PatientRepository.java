package fr.cnam.patientmvcwiththymeleaf.repositories;

import fr.cnam.patientmvcwiththymeleaf.entities.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {
  Page<Patient> findByNameContainingIgnoreCase(String name, Pageable pageable);
}

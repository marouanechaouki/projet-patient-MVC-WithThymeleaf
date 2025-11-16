package fr.cnam.patientmvcwiththymeleaf.sec.repositories;

import fr.cnam.patientmvcwiththymeleaf.sec.entities.AppRole;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppRoleRepository extends JpaRepository<AppRole, Long> {
    AppRole findByRoleName(String roleName);
}

package fr.cnam.patientmvcwiththymeleaf.sec.repositories;

import fr.cnam.patientmvcwiththymeleaf.sec.entities.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, String> {
    AppUser findByUsername(String username);
    AppUser findByUsernameAndPassword(String username, String password);

}

package fr.cnam.patientmvcwiththymeleaf.sec.service;

import fr.cnam.patientmvcwiththymeleaf.sec.entities.AppRole;
import fr.cnam.patientmvcwiththymeleaf.sec.entities.AppUser;
import fr.cnam.patientmvcwiththymeleaf.sec.repositories.AppRoleRepository;
import fr.cnam.patientmvcwiththymeleaf.sec.repositories.AppUserRepository;
import groovy.util.logging.Slf4j;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@Slf4j
@AllArgsConstructor
@Transactional
public class SecurityServiceImpl implements SecurityService {

    private AppUserRepository appUserRepository;
    private AppRoleRepository appRoleRepository;
    private PasswordEncoder passwordEncoder;

    @Override
    public AppUser saveNewUser(String userName, String password, String rePassword) {
        if (!password.equals(rePassword)) {
            throw new RuntimeException("Passwords don't match");
        }
        String hashedPassword = passwordEncoder.encode(password);
        AppUser appUser = new AppUser();
        appUser.setUserId(UUID.randomUUID().toString());
        appUser.setUsername(userName);
        appUser.setPassword(hashedPassword);
        appUser.setActive(true);
        return appUserRepository.save(appUser);
    }

    @Override
    public AppRole saveNewRole(String roleName, String description) {
        AppRole appRole = appRoleRepository.findByRoleName(roleName);
        if (appRole != null) {throw new RuntimeException ("Role " + roleName + " already exists");}
        appRole = new AppRole();
        appRole.setRoleName(roleName);
        appRole.setDescription(description);
        return appRoleRepository.save(appRole);
    }

    @Override
    public void addRoleToUser(String username, String roleName) {
        AppUser  appUser = appUserRepository.findByUsername(username);
        if (appUser == null) {throw new RuntimeException ("User " + username + " not found");}
        AppRole appRole = appRoleRepository.findByRoleName(roleName);
        if (appRole == null) {throw new RuntimeException ("Role " + roleName + " not found");}
        appUser.getRoles().add(appRole);
        appUserRepository.save(appUser); //on charge un user on lui ajoute un role et apres faut l'enregistrer (faire update)

    }

    @Override
    public void removeRoleToUser(String username, String roleName) {
        AppUser  appUser = appUserRepository.findByUsername(username);
        if (appUser == null) {throw new RuntimeException ("User " + username + " not found");}
        AppRole appRole = appRoleRepository.findByRoleName(roleName);
        if (appRole == null) {throw new RuntimeException ("Role " + roleName + " not found");}
        appUser.getRoles().remove(appRole);
        appUserRepository.save(appUser);
    }

    @Override
    public AppUser loadUserByUsername(String username) {
        return appUserRepository.findByUsername(username);
    }
}

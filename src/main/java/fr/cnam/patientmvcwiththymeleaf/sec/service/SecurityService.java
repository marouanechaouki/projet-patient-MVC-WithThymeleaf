package fr.cnam.patientmvcwiththymeleaf.sec.service;

import fr.cnam.patientmvcwiththymeleaf.sec.entities.AppRole;
import fr.cnam.patientmvcwiththymeleaf.sec.entities.AppUser;

public interface SecurityService   {
    AppUser saveNewUser(String userName, String password,String rePassword);
    AppRole saveNewRole(String roleName, String description);
    void addRoleToUser(String username, String roleName);
    void removeRoleToUser(String username, String roleName);
    AppUser loadUserByUsername(String username);
}

package fr.cnam.patientmvcwiththymeleaf;

import fr.cnam.patientmvcwiththymeleaf.entities.Patient;
import fr.cnam.patientmvcwiththymeleaf.repositories.PatientRepository;
import fr.cnam.patientmvcwiththymeleaf.sec.service.SecurityService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;

@SpringBootApplication
public class PatientMvcWithThymeleafApplication {

    public static void main(String[] args) {
        SpringApplication.run(PatientMvcWithThymeleafApplication.class, args);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    CommandLineRunner commandLineRunner(PatientRepository patientRepository,SecurityService securityService){
        return args  -> {
            patientRepository.save(new Patient(null,"Mohamed",new Date(),false,200));
            patientRepository.save(new Patient(null,"Marouane",new Date(),true,100));
            patientRepository.save(new Patient(null,"Lamiaa",new Date(),false,320));
            patientRepository.save(new Patient(null,"Samira",new Date(),true,400));
            patientRepository.findAll().forEach(System.out::println);

            securityService.saveNewUser("Mohamed","1234","1234");
            securityService.saveNewUser("Marouane","1234","1234");
            securityService.saveNewUser("Lamia","1234","1234");

            securityService.saveNewRole("USER","");
            securityService.saveNewRole("ADMIN","");

            securityService.addRoleToUser("Mohamed","USER");
            securityService.addRoleToUser("Mohamed","ADMIN");
            securityService.addRoleToUser("Marouane","USER");
            securityService.addRoleToUser("Lamia","USER");
        };
    }
}

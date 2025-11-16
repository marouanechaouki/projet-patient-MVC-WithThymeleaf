package fr.cnam.patientmvcwiththymeleaf.sec;

import fr.cnam.patientmvcwiththymeleaf.sec.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
    private UserDetailsServiceImpl  userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;
    // Le Bean signifie que lors du demarrage demmarre cette methode
    // 🔹 Définir les utilisateurs en mémoire
    //@Bean
    public UserDetailsService userDetailsService() {
        PasswordEncoder encoderPWD = new BCryptPasswordEncoder();
        String encodedPWD = encoderPWD.encode("1234");
        System.out.println("Encoded PWD: " + encodedPWD);
        UserDetails user1 = User.withUsername("user1")
                .password(encodedPWD) // {noop} = pas d'encodage (à remplacer par BCrypt en prod)
                .roles("USER")
                .build();

        UserDetails user2 = User.withUsername("user2")
                .password(encoderPWD.encode("2345"))
                .roles("USER")
                .build();

        UserDetails admin = User.withUsername("admin")
                .password(encoderPWD.encode("3456"))
                .roles("ADMIN", "USER")
                .build();

        return new InMemoryUserDetailsManager(user1, user2, admin);
    }

    //Partie athentication by JDBC: AVEC SQL
    //@Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        JdbcUserDetailsManager jdbcUserDetailsManager = new JdbcUserDetailsManager(dataSource);

        // Requête pour récupérer les utilisateurs
        jdbcUserDetailsManager.setUsersByUsernameQuery(
                "select username as principal, password as credentials, active " +
                        "from users where username=?"
        );

        // Requête pour récupérer les rôles
        jdbcUserDetailsManager.setAuthoritiesByUsernameQuery(
                "select username as principal, role as role " +
                        "from users_roles where username=?"
        );

        // Les rôles en base seront stockés comme "ADMIN", "USER"
        // et Spring Security attend "ROLE_ADMIN", "ROLE_USER"
        jdbcUserDetailsManager.setRolePrefix("ROLE_");

        return jdbcUserDetailsManager;
    }

    //@Bean
    public UserDetailsService   userDetailsServiceBean() {
        return userDetailsService;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    // 🔹 Définir la sécurité HTTP
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/formPatient/**", "/save/**","/edit/**","/delete/**").hasAuthority("ADMIN") //hasRole dans JDBC Authenticationcet inMemory
                        .requestMatchers("/patient/**").hasAnyAuthority("USER", "ADMIN")
                        .requestMatchers("/home").permitAll()
                        .anyRequest().authenticated()
                )
                //.formLogin(Customizer.withDefaults()) ca Par défaut, formLogin(Customizer.withDefaults()) dans Spring Security :
                //redirige toujours vers / après authentification,
                .formLogin(form -> form
                        //.loginPage("/login") // optionnel si tu veux une page custom
                        .defaultSuccessUrl("/patient", true) // redirige TOUJOURS vers /patient
                        .permitAll()
                )

                .exceptionHandling(e -> e.accessDeniedPage("/403"));

        return http.build();
    }





  /*  @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance(); // accepte les mots de passe en clair
    }*/
}



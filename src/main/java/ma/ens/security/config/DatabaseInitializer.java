package ma.ens.security.config;

import ma.ens.security.entities.Role;
import ma.ens.security.entities.User;
import ma.ens.security.repositories.RoleRepository;
import ma.ens.security.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Initialise la base de données avec des utilisateurs de test au démarrage.
 * Les mots de passe sont encodés avec BCrypt.
 */
@Component
public class DatabaseInitializer {

    @Bean
    CommandLineRunner init(RoleRepository roleRepo,
                           UserRepository userRepo,
                           BCryptPasswordEncoder encoder) {
        return args -> {
            // Evite de dupliquer si la BDD est déjà peuplée
            if (roleRepo.count() > 0) return;

            Role adminRole = roleRepo.save(new Role(null, "ROLE_ADMIN"));
            Role userRole  = roleRepo.save(new Role(null, "ROLE_USER"));

            userRepo.save(new User(null, "admin", encoder.encode("1234"),
                                   true, List.of(adminRole, userRole)));
            userRepo.save(new User(null, "user", encoder.encode("1111"),
                                   true, List.of(userRole)));

            System.out.println("✅ BDD initialisée — admin/1234 · user/1111");
        };
    }
}

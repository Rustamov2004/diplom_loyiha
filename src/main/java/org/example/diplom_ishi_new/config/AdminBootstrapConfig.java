package org.example.diplom_ishi_new.config;

import org.example.diplom_ishi_new.user.Role;
import org.example.diplom_ishi_new.user.AccountStatus;
import org.example.diplom_ishi_new.user.User;
import org.example.diplom_ishi_new.user.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrapConfig {

    @Bean
    public ApplicationRunner adminBootstrap(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            boolean hasAdmin = userRepository.findAll().stream()
                    .anyMatch(user -> user.getRole() == Role.ADMIN);
            if (hasAdmin || userRepository.existsByUsername("admin")) {
                return;
            }

            User admin = new User("admin", passwordEncoder.encode("Admin123!"), "System Admin", Role.ADMIN);
            admin.setDepartment("Tizim boshqaruvi");
            admin.setPosition("Administrator");
            admin.setStatus(AccountStatus.ACTIVE);
            userRepository.save(admin);
        };
    }
}

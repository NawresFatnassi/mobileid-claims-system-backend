package com.mobileid.config;

import com.mobileid.document.User;
import com.mobileid.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String adminEmail = "admin@mobileid.tn";

        if (userRepository.findByEmail(adminEmail).isEmpty()) {
            User admin = new User();
            admin.setName("Super Admin");
            admin.setEmail(adminEmail);
            admin.setRole("Super Administrateur");
            admin.setPassword(passwordEncoder.encode("Temp@123"));

            userRepository.save(admin);

            System.out.println("✅ Admin par défaut créé : admin@mobileid.tn / Temp@123");
        }
    }
}

package com.dinesync.backend.admin;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SuperAdminSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SuperAdminSeeder.class);

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String seedUsername;
    private final String seedPassword;

    public SuperAdminSeeder(AdminUserRepository adminUserRepository,
                             PasswordEncoder passwordEncoder,
                             @Value("${dinesync.admin.seed-username}") String seedUsername,
                             @Value("${dinesync.admin.seed-password}") String seedPassword) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedUsername = seedUsername;
        this.seedPassword = seedPassword;
    }

    @Override
    public void run(String... args) {
        if (adminUserRepository.existsByUsername(seedUsername)) {
            return;
        }
        AdminUser superAdmin = AdminUser.builder()
                .username(seedUsername)
                .passwordHash(passwordEncoder.encode(seedPassword))
                .role(AdminRole.SUPER_ADMIN)
                .restaurant(null)
                .build();
        adminUserRepository.save(superAdmin);
        log.warn("Seeded default Super Admin '{}'. Change this password immediately in a real deployment.", seedUsername);
    }
}

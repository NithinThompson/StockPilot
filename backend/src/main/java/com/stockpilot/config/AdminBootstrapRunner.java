package com.stockpilot.config;

import com.stockpilot.entity.Role;
import com.stockpilot.entity.User;
import com.stockpilot.repository.RoleRepository;
import com.stockpilot.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final String fullName;
    private final String username;
    private final String email;
    private final String password;

    public AdminBootstrapRunner(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin.enabled:true}") boolean enabled,
            @Value("${app.bootstrap.admin.full-name:System Administrator}") String fullName,
            @Value("${app.bootstrap.admin.username:admin}") String username,
            @Value("${app.bootstrap.admin.email:admin@stockpilot.io}") String email,
            @Value("${app.bootstrap.admin.password:}") String password) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }
        Role adminRole = roleRepository.findByRoleName("ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ADMIN")));
        roleRepository.findByRoleName("STAFF")
                .orElseGet(() -> roleRepository.save(new Role("STAFF")));

        if (userRepository.existsByUsername(username)) {
            return;
        }
        if (password == null || password.isBlank()) {
            log.warn("Initial admin user '{}' not created because BOOTSTRAP_ADMIN_PASSWORD is not set.", username);
            return;
        }

        User admin = new User();
        admin.setFullName(fullName);
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setActive(true);
        admin.setRoles(Set.of(adminRole));
        userRepository.save(admin);
        log.info("Initialized default ADMIN account '{}'.", username);
    }
}

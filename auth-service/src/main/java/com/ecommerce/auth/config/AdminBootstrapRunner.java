package com.ecommerce.auth.config;

import com.ecommerce.auth.model.User;
import com.ecommerce.auth.repository.UserRepository;
import com.ecommerce.common.security.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Ensures at least one ADMIN account exists so the admin portal has somewhere to start
 * (there is otherwise no way to reach ADMIN, since /v1/auth/register always creates CUSTOMER).
 * Override app.admin-bootstrap.email/password in application.yml before any real deployment.
 */
@Component
public class AdminBootstrapRunner implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final String email;
	private final String password;

	public AdminBootstrapRunner(UserRepository userRepository, PasswordEncoder passwordEncoder,
			@Value("${app.admin-bootstrap.email:admin@ecommerce.local}") String email,
			@Value("${app.admin-bootstrap.password:Admin@12345}") String password) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.email = email;
		this.password = password;
	}

	@Override
	public void run(String... args) {
		if (userRepository.existsByEmail(email)) {
			return;
		}
		User admin = new User(UUID.randomUUID().toString(), email, passwordEncoder.encode(password), "Admin", Role.ADMIN);
		userRepository.save(admin);
		log.info("Bootstrapped initial admin account: {}", email);
	}
}

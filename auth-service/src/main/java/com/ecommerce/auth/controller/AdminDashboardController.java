package com.ecommerce.auth.controller;

import com.ecommerce.auth.dto.UsersSummaryResponse;
import com.ecommerce.auth.repository.UserRepository;
import com.ecommerce.common.security.Role;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@RestController
public class AdminDashboardController {

	private final UserRepository userRepository;

	public AdminDashboardController(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@GetMapping("/v1/admin/dashboard/users-summary")
	public UsersSummaryResponse usersSummary() {
		long total = userRepository.count();
		long admins = userRepository.countByRole(Role.ADMIN);
		long customers = userRepository.countByRole(Role.CUSTOMER);
		long recent = userRepository.countByCreatedAtAfter(Instant.now().minus(7, ChronoUnit.DAYS));
		return new UsersSummaryResponse(total, admins, customers, recent);
	}
}

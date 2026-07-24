package com.ecommerce.auth.service;

import com.ecommerce.auth.dto.AdminUserListResponse;
import com.ecommerce.auth.dto.AdminUserResponse;
import com.ecommerce.auth.dto.CreateUserRequest;
import com.ecommerce.auth.dto.UpdateUserRequest;
import com.ecommerce.auth.model.User;
import com.ecommerce.auth.repository.UserRepository;
import com.ecommerce.common.exception.ApiException;
import com.ecommerce.common.security.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AdminUserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuditLogService auditLogService;

	public AdminUserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
			AuditLogService auditLogService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.auditLogService = auditLogService;
	}

	public AdminUserListResponse list(String search, int page, int pageSize) {
		Page<User> result;
		if (search == null || search.isBlank()) {
			result = userRepository.findAll(PageRequest.of(page - 1, pageSize));
		} else {
			result = userRepository.findByEmailContainingIgnoreCaseOrNameContainingIgnoreCase(search, search,
					PageRequest.of(page - 1, pageSize));
		}
		var items = result.getContent().stream().map(AdminUserResponse::from).toList();
		return new AdminUserListResponse(items, page, pageSize, result.getTotalElements());
	}

	public AdminUserResponse get(String id) {
		return AdminUserResponse.from(find(id));
	}

	@Transactional
	public AdminUserResponse create(String actorId, CreateUserRequest request) {
		if (userRepository.existsByEmail(request.email())) {
			throw new ApiException(HttpStatus.CONFLICT, "EMAIL_TAKEN", "An account with this email already exists");
		}
		Role role = parseRole(request.role());
		User user = new User(UUID.randomUUID().toString(), request.email(),
				passwordEncoder.encode(request.password()), request.name(), role);
		userRepository.save(user);
		audit(actorId, "CREATE", user.getId(), "created user " + user.getEmail() + " with role " + role);
		return AdminUserResponse.from(user);
	}

	@Transactional
	public AdminUserResponse update(String actorId, String id, UpdateUserRequest request) {
		User user = find(id);
		if (request.name() != null) {
			user.setName(request.name());
		}
		if (request.email() != null && !request.email().isBlank() && !request.email().equals(user.getEmail())) {
			if (userRepository.existsByEmail(request.email())) {
				throw new ApiException(HttpStatus.CONFLICT, "EMAIL_TAKEN", "An account with this email already exists");
			}
			user.setEmail(request.email());
		}
		if (request.role() != null && !request.role().isBlank()) {
			user.setRole(parseRole(request.role()));
		}
		userRepository.save(user);
		audit(actorId, "UPDATE", user.getId(), "updated user " + user.getEmail());
		return AdminUserResponse.from(user);
	}

	@Transactional
	public void delete(String actorId, String id) {
		User user = find(id);
		userRepository.delete(user);
		audit(actorId, "DELETE", id, "deleted user " + user.getEmail());
	}

	private void audit(String actorId, String action, String entityId, String details) {
		String actorEmail = userRepository.findById(actorId).map(User::getEmail).orElse(null);
		auditLogService.record(actorId, actorEmail, action, "USER", entityId, details);
	}

	private User find(String id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "No user exists with id " + id));
	}

	private Role parseRole(String value) {
		try {
			return Role.valueOf(value.toUpperCase());
		} catch (IllegalArgumentException ex) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_ROLE", "Unknown role: " + value);
		}
	}
}

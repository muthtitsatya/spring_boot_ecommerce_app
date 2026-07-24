package com.ecommerce.auth.controller;

import com.ecommerce.auth.dto.AdminUserListResponse;
import com.ecommerce.auth.dto.AdminUserResponse;
import com.ecommerce.auth.dto.CreateUserRequest;
import com.ecommerce.auth.dto.UpdateUserRequest;
import com.ecommerce.auth.service.AdminUserService;
import com.ecommerce.common.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/admin/users")
public class AdminUserController {

	private final AdminUserService adminUserService;

	public AdminUserController(AdminUserService adminUserService) {
		this.adminUserService = adminUserService;
	}

	@GetMapping
	public AdminUserListResponse list(
			@RequestParam(required = false) String search,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(name = "page_size", defaultValue = "20") int pageSize) {
		return adminUserService.list(search, page, pageSize);
	}

	@GetMapping("/{id}")
	public AdminUserResponse get(@PathVariable String id) {
		return adminUserService.get(id);
	}

	@PostMapping
	public ResponseEntity<AdminUserResponse> create(@Valid @RequestBody CreateUserRequest request) {
		var response = adminUserService.create(CurrentUser.userId(), request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PutMapping("/{id}")
	public AdminUserResponse update(@PathVariable String id, @RequestBody UpdateUserRequest request) {
		return adminUserService.update(CurrentUser.userId(), id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable String id) {
		adminUserService.delete(CurrentUser.userId(), id);
		return ResponseEntity.noContent().build();
	}
}

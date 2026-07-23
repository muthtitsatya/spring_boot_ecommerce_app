package com.ecommerce.auth.controller;

import com.ecommerce.auth.dto.MeResponse;
import com.ecommerce.auth.repository.UserRepository;
import com.ecommerce.common.exception.ApiException;
import com.ecommerce.common.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeController {

	private final UserRepository userRepository;

	public MeController(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@GetMapping("/v1/me")
	public MeResponse me() {
		var user = userRepository.findById(CurrentUser.userId())
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));
		return new MeResponse(user.getId(), user.getEmail(), user.getName());
	}
}

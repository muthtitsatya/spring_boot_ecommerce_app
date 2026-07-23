package com.ecommerce.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ecommerce.common.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

public class UnauthorizedEntryPoint implements AuthenticationEntryPoint {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
			throws IOException {
		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.getWriter().write(MAPPER.writeValueAsString(
				ErrorResponse.of("UNAUTHORIZED", "Missing or invalid authentication token")));
	}
}

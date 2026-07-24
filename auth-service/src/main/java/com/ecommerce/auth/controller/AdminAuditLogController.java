package com.ecommerce.auth.controller;

import com.ecommerce.auth.dto.AuditLogListResponse;
import com.ecommerce.auth.dto.AuditLogResponse;
import com.ecommerce.auth.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/admin/users/audit-logs")
public class AdminAuditLogController {

	private final AuditLogRepository auditLogRepository;

	public AdminAuditLogController(AuditLogRepository auditLogRepository) {
		this.auditLogRepository = auditLogRepository;
	}

	@GetMapping
	public AuditLogListResponse list(
			@RequestParam(required = false) String entityType,
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(name = "page_size", defaultValue = "20") int pageSize) {
		Page<com.ecommerce.auth.model.AuditLog> result = (entityType == null || entityType.isBlank())
				? auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page - 1, pageSize))
				: auditLogRepository.findByEntityTypeOrderByCreatedAtDesc(entityType, PageRequest.of(page - 1, pageSize));
		var items = result.getContent().stream().map(AuditLogResponse::from).toList();
		return new AuditLogListResponse(items, page, pageSize, result.getTotalElements());
	}
}

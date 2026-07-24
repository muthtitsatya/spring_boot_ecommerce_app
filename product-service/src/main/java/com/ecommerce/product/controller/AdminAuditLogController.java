package com.ecommerce.product.controller;

import com.ecommerce.product.dto.AuditLogListResponse;
import com.ecommerce.product.dto.AuditLogResponse;
import com.ecommerce.product.repository.AuditLogRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/admin/products/audit-logs")
public class AdminAuditLogController {

	private final AuditLogRepository auditLogRepository;

	public AdminAuditLogController(AuditLogRepository auditLogRepository) {
		this.auditLogRepository = auditLogRepository;
	}

	@GetMapping
	public AuditLogListResponse list(
			@RequestParam(defaultValue = "1") int page,
			@RequestParam(name = "page_size", defaultValue = "20") int pageSize) {
		var result = auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page - 1, pageSize));
		var items = result.getContent().stream().map(AuditLogResponse::from).toList();
		return new AuditLogListResponse(items, page, pageSize, result.getTotalElements());
	}
}

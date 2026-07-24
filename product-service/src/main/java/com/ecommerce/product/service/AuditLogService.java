package com.ecommerce.product.service;

import com.ecommerce.product.model.AuditLog;
import com.ecommerce.product.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuditLogService {

	private final AuditLogRepository auditLogRepository;

	public AuditLogService(AuditLogRepository auditLogRepository) {
		this.auditLogRepository = auditLogRepository;
	}

	public void record(String actorId, String action, String entityId, String details) {
		auditLogRepository.save(new AuditLog(UUID.randomUUID().toString(), actorId, null, action, "PRODUCT",
				entityId, details));
	}
}

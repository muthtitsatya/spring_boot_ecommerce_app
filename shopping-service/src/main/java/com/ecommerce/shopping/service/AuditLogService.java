package com.ecommerce.shopping.service;

import com.ecommerce.shopping.model.AuditLog;
import com.ecommerce.shopping.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuditLogService {

	private final AuditLogRepository auditLogRepository;

	public AuditLogService(AuditLogRepository auditLogRepository) {
		this.auditLogRepository = auditLogRepository;
	}

	public void record(String actorId, String action, String entityId, String details) {
		auditLogRepository.save(new AuditLog(UUID.randomUUID().toString(), actorId, action, "ORDER", entityId, details));
	}
}

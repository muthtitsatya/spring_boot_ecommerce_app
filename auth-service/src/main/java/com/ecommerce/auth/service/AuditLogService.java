package com.ecommerce.auth.service;

import com.ecommerce.auth.model.AuditLog;
import com.ecommerce.auth.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuditLogService {

	private final AuditLogRepository auditLogRepository;

	public AuditLogService(AuditLogRepository auditLogRepository) {
		this.auditLogRepository = auditLogRepository;
	}

	public void record(String actorId, String actorEmail, String action, String entityType, String entityId,
			String details) {
		auditLogRepository.save(new AuditLog(UUID.randomUUID().toString(), actorId, actorEmail, action, entityType,
				entityId, details));
	}
}

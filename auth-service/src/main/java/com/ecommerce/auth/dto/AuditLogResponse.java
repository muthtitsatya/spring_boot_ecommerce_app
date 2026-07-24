package com.ecommerce.auth.dto;

import com.ecommerce.auth.model.AuditLog;

import java.time.Instant;

public record AuditLogResponse(String id, String actorId, String actorEmail, String action, String entityType,
		String entityId, String details, Instant createdAt) {

	public static AuditLogResponse from(AuditLog log) {
		return new AuditLogResponse(log.getId(), log.getActorId(), log.getActorEmail(), log.getAction(),
				log.getEntityType(), log.getEntityId(), log.getDetails(), log.getCreatedAt());
	}
}

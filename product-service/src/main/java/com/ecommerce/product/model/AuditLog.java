package com.ecommerce.product.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

	@Id
	private String id;

	@Column(name = "actor_id")
	private String actorId;

	@Column(name = "actor_email")
	private String actorEmail;

	@Column(nullable = false)
	private String action;

	@Column(name = "entity_type", nullable = false)
	private String entityType;

	@Column(name = "entity_id")
	private String entityId;

	private String details;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt = Instant.now();

	protected AuditLog() {
	}

	public AuditLog(String id, String actorId, String actorEmail, String action, String entityType,
			String entityId, String details) {
		this.id = id;
		this.actorId = actorId;
		this.actorEmail = actorEmail;
		this.action = action;
		this.entityType = entityType;
		this.entityId = entityId;
		this.details = details;
	}

	public String getId() {
		return id;
	}

	public String getActorId() {
		return actorId;
	}

	public String getActorEmail() {
		return actorEmail;
	}

	public String getAction() {
		return action;
	}

	public String getEntityType() {
		return entityType;
	}

	public String getEntityId() {
		return entityId;
	}

	public String getDetails() {
		return details;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}

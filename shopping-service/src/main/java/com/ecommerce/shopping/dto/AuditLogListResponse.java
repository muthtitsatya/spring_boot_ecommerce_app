package com.ecommerce.shopping.dto;

import java.util.List;

public record AuditLogListResponse(List<AuditLogResponse> items, int page, int pageSize, long total) {
}

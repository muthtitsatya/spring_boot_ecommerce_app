package com.ecommerce.auth.dto;

import java.util.List;

public record AdminUserListResponse(List<AdminUserResponse> items, int page, int pageSize, long total) {
}

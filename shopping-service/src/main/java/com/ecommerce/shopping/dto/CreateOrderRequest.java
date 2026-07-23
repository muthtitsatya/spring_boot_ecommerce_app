package com.ecommerce.shopping.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(@NotNull @Valid ShippingAddress shippingAddress) {
}

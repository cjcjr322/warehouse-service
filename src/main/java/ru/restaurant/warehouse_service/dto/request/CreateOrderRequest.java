package ru.restaurant.warehouse_service.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class CreateOrderRequest {
    @NotEmpty(message = "Order must contain at least one dish")
    @Valid
    private List<OrderItemRequest> items;
}
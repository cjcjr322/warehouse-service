package ru.restaurant.warehouse_service.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class HotOfferResponse {
    private Long dishId;
    private String dishName;
    private int priorityScore;
    private String reason;
    private List<String> expiringIngredients;
}
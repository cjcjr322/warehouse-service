package ru.restaurant.warehouse_service.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import ru.restaurant.warehouse_service.entity.RecipeItem;

import java.util.List;

@Data
public class CreateDishRequest {
    @NotBlank(message = "Dish name is required")
    private String name;

    @NotEmpty(message = "Dish must have at least one ingredient")
    @Valid
    private List<RecipeItemRequest> ingredients;
}
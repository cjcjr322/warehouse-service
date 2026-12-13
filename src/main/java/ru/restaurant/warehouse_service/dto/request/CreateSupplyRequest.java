package ru.restaurant.warehouse_service.dto.request;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateSupplyRequest {
    @NotBlank(message = "Supply number is not required")
    private String supplyNumber;

    @NotEmpty(message = "Supply must contain at least one batch")
    @Valid
    private List<CreateBatchRequest> batches;
}

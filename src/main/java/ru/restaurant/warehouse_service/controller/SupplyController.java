package ru.restaurant.warehouse_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.restaurant.warehouse_service.dto.request.CreateSupplyRequest;
import ru.restaurant.warehouse_service.entity.Supply;
import ru.restaurant.warehouse_service.service.SupplyService;

@RestController
@RequestMapping("/api/supplies")
@RequiredArgsConstructor
public class SupplyController {

    private final SupplyService supplyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Supply createSupply(@RequestBody CreateSupplyRequest request) {
        return supplyService.createSupply(request);
    }
}
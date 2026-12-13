package ru.restaurant.warehouse_service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.restaurant.warehouse_service.entity.Batch;
import ru.restaurant.warehouse_service.service.StockService;
import ru.restaurant.warehouse_service.dto.response.HotOfferResponse;
import ru.restaurant.warehouse_service.service.HotOfferService;
import java.util.List;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;
    private final HotOfferService hotOfferService;

    @GetMapping
    public Map<String, BigDecimal> getStock() {
        return stockService.getCurrentStock();
    }

    @GetMapping("/expiring")
    public List<Batch> getExpiringBatches(@RequestParam(defaultValue = "3") int days) {
        return stockService.getExpiringBatches(days);
    }

    @GetMapping("/hot-offers")
    public List<HotOfferResponse> getHotOffers() {
        return hotOfferService.getHotOffers();
    }
}
package ru.restaurant.warehouse_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.restaurant.warehouse_service.entity.Batch;
import ru.restaurant.warehouse_service.repository.BatchRepository;
import ru.restaurant.warehouse_service.repository.ProductRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StockService {

    private final BatchRepository batchRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public Map<String, BigDecimal> getCurrentStock() {
        List<Batch> validBatches = batchRepository.findAll();
        Map<String, BigDecimal> stock = new HashMap<>();

        for (Batch batch : validBatches) {
            if (batch.getExpirationDate().isBefore(LocalDate.now())) {
                continue;
            }
            String productName = batch.getProduct().getName();
            stock.merge(productName, batch.getQuantity(), BigDecimal::add);
        }
        return stock;
    }

    @Transactional(readOnly = true)
    public List<Batch> getExpiringBatches(int daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate deadline = today.plusDays(daysAhead);
        return batchRepository.findExpiringBatches(today, deadline);
    }
}
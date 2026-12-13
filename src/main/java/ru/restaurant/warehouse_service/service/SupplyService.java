package ru.restaurant.warehouse_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.restaurant.warehouse_service.dto.request.CreateBatchRequest;
import ru.restaurant.warehouse_service.dto.request.CreateSupplyRequest;
import ru.restaurant.warehouse_service.entity.Batch;
import ru.restaurant.warehouse_service.entity.Product;
import ru.restaurant.warehouse_service.entity.Supply;
import ru.restaurant.warehouse_service.repository.BatchRepository;
import ru.restaurant.warehouse_service.repository.ProductRepository;
import ru.restaurant.warehouse_service.repository.SupplyRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplyService {

    private final SupplyRepository supplyRepository;
    private final ProductRepository productRepository;
    private final BatchRepository batchRepository;

    @Transactional
    public Supply createSupply(CreateSupplyRequest request) {
        Supply supply = Supply.builder()
                .supplyNumber(request.getSupplyNumber())
                .createdAt(LocalDateTime.now())
                .build();
        supply = supplyRepository.save(supply);

        List<Batch> batches = new ArrayList<>();
        for (CreateBatchRequest batchReq : request.getBatches()) {
            Product product = productRepository.findById(batchReq.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + batchReq.getProductId()));

            Batch batch = Batch.builder()
                    .supply(supply)
                    .product(product)
                    .quantity(batchReq.getQuantity())
                    .expirationDate(batchReq.getExpirationDate())
                    .createdAt(LocalDateTime.now())
                    .build();
            batches.add(batch);
        }
        batchRepository.saveAll(batches);

        return supply;
    }
}
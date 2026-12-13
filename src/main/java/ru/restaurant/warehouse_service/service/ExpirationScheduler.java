package ru.restaurant.warehouse_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.restaurant.warehouse_service.entity.Batch;
import ru.restaurant.warehouse_service.repository.BatchRepository;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpirationScheduler {

    private final BatchRepository batchRepository;

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void writeOffExpiredBatches() {
        log.info("Запуск задачи по автоматическому списанию просроченных продуктов...");
        LocalDate today = LocalDate.now();

        List<Batch> expiredBatches = batchRepository.findAll().stream()
                .filter(b -> b.getExpirationDate().isBefore(today) && b.getQuantity().signum() > 0)
                .toList();

        if (expiredBatches.isEmpty()) {
            log.info("Просроченных партий не найдено. Списание не требуется.");
            return;
        }

        for (Batch batch : expiredBatches) {
            log.warn("Списание просроченной партии ID: {}, Продукт: {}, Количество: {}, Срок годности истек: {}",
                    batch.getId(),
                    batch.getProduct().getName(),
                    batch.getQuantity(),
                    batch.getExpirationDate());

            batch.setQuantity(java.math.BigDecimal.ZERO);
            batchRepository.save(batch);
        }

        log.info("Задача завершена. Списано партий: {}", expiredBatches.size());
    }
}
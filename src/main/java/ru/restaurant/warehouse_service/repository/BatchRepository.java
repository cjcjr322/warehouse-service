package ru.restaurant.warehouse_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.restaurant.warehouse_service.entity.Batch;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BatchRepository extends JpaRepository<Batch, Long> {
    @Query("SELECT b FROM Batch b WHERE b.product.id = :productId AND b.quantity > 0 AND b.expirationDate >= :today ORDER BY b.expirationDate ASC")
    List<Batch> findValidBatchesByProductIdOrderByExpirationDate(Long productId, LocalDate today);

    @Query("SELECT b FROM Batch b WHERE b.quantity > 0 AND b.expirationDate BETWEEN :today AND :deadline ORDER BY b.expirationDate ASC")
    List<Batch> findExpiringBatches(LocalDate today, LocalDate deadline);
}
